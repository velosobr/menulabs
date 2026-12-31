package io.github.velosobr.menulabs.app.session

import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.respondJson
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

typealias Answer = suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData

/** Follows the rules of ADR 12: a refresh token works until its successor is used, and after that it ends the session. */
class FakeSessionServer(private val answer: Answer = { respondJson(contractExample("account")) }) {

    class Request(val path: String, val token: String?, val body: String)

    private class ServerSession(val email: String) {
        var lastUsed: String? = null
        val previous: MutableMap<String, String> = ConcurrentHashMap()
        var accessToken = ""
    }

    val requests = CopyOnWriteArrayList<Request>()
    val renewals get() = requests.count { it.path == "/api/auth/refresh" }

    /** Answers a renewal before the rules do, or lets it pass with null. */
    var interceptRenewal: Answer? = null
    var interceptSignIn: Answer? = null

    /** The server renews, and this decides what arrives. */
    var deliverRenewal: suspend MockRequestHandleScope.(HttpResponseData) -> HttpResponseData = { it }
    var isUnreachable = false

    private val passwords = mapOf("dono@example.com" to "example-password", "ana@example.com" to "other-password")
    private val sessions = CopyOnWriteArrayList<ServerSession>()
    private var issued = 0

    val openSessions get() = sessions.size

    fun engine(dispatcher: CoroutineDispatcher? = null): MockEngine = MockEngine(
        MockEngineConfig().apply {
            dispatcher?.let { this.dispatcher = it }
            reuseHandlers = true
            addHandler { handle(it) }
        },
    )

    fun expireAccessTokens() = sessions.forEach { it.accessToken = "expired" }

    fun endSessions() = sessions.clear()

    fun emailOf(accessToken: String?): String? = sessions.find { it.accessToken == accessToken }?.email

    private suspend fun MockRequestHandleScope.handle(request: HttpRequestData): HttpResponseData {
        val body = request.body.toByteArray().decodeToString()
        val token = request.headers[HttpHeaders.Authorization]?.removePrefix("Bearer ")
        requests += Request(request.url.encodedPath, token, body)
        if (isUnreachable) throw kotlinx.io.IOException("unreachable")
        return when (request.url.encodedPath) {
            "/api/auth/sessions" -> interceptSignIn?.invoke(this, request) ?: signIn(fieldsOf(body))
            "/api/auth/refresh" -> interceptRenewal?.invoke(this, request) ?: deliverRenewal(renew(fieldsOf(body).text("refreshToken")))
            "/api/auth/sign-out" -> {
                sessions.removeIf { fieldsOf(body).text("refreshToken") in it.previous }
                respond("", HttpStatusCode.NoContent)
            }
            else -> if (emailOf(token) == null) refuse() else answer(request)
        }
    }

    private fun MockRequestHandleScope.signIn(credentials: JsonObject): HttpResponseData {
        check(credentials.text("refreshTokenDelivery") == "BODY")
        val email = credentials.text("email")
        if (passwords[email] != credentials.text("password")) {
            return respondJson(contractExample("problem-invalid-credentials"), HttpStatusCode.UnprocessableEntity)
        }
        val session = ServerSession(email).also { sessions += it }
        return respondJson(issue(session, previous = ""))
    }

    private fun MockRequestHandleScope.renew(refreshToken: String): HttpResponseData {
        val session = sessions.find { refreshToken in it.previous } ?: return refuse()
        val isRepeated = refreshToken == session.lastUsed
        val isNext = session.previous[refreshToken] == session.lastUsed.orEmpty()
        if (!isRepeated && !isNext) {
            sessions -= session
            return refuse()
        }
        session.lastUsed = refreshToken
        return respondJson(issue(session, previous = refreshToken))
    }

    private fun issue(session: ServerSession, previous: String): JsonElement {
        val number = ++issued
        session.previous["refresh-$number"] = previous
        session.accessToken = "access-$number"
        return buildJsonObject {
            put("accessToken", session.accessToken)
            put("expiresInSeconds", 900)
            put("refreshToken", "refresh-$number")
        }
    }

    private fun MockRequestHandleScope.refuse() = respondJson(contractExample("problem-unauthorized"), HttpStatusCode.Unauthorized)

    private fun fieldsOf(body: String) = Json.parseToJsonElement(body).jsonObject

    private fun JsonObject.text(name: String) = getValue(name).jsonPrimitive.content
}
