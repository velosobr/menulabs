package io.github.velosobr.menulabs.bff.session

import com.sun.net.httpserver.HttpExchange
import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.DASHBOARD_URL
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.respond
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

val ACCESS_TOKEN = listOf("eyJhbGciOiJIUzI1NiJ9", "eyJzdWIiOiJleGFtcGxlIn0", "example-signature").joinToString(".")
const val REFRESH_TOKEN = "mlr_example-refresh-token"
const val NEXT_REFRESH_TOKEN = "mlr_next-example-refresh-token"

abstract class SessionTest : BffTest() {

    protected val jsonMapper = JsonMapper()

    protected fun answerWithSession(status: Int = 200, refreshToken: String = NEXT_REFRESH_TOKEN) {
        backend.answer = { it.respondWithSession(status, refreshToken) }
    }

    protected fun answerWithProblem(status: Int, code: String) {
        backend.answer = { it.respondWithProblem(status, code) }
    }

    protected fun post(
        path: String,
        body: String,
        origin: String? = null,
        cookie: String? = null,
        from: RestTestClient = client,
    ): RestTestClient.ResponseSpec =
        from.post().uri("/api/auth/$path")
            .headers { headers ->
                origin?.let { headers.set(HttpHeaders.ORIGIN, it) }
                cookie?.let { headers.set(HttpHeaders.COOKIE, "$SESSION_COOKIE=$it") }
            }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()

    protected fun postFromDashboard(path: String, body: String = "{}", cookie: String? = null) = post(path, body, DASHBOARD_URL, cookie)

    protected fun signInRequest(delivery: String) =
        """{"email":"beatriz@brasa27.example","password":"costela na brasa","refreshTokenDelivery":"$delivery"}"""

    protected fun registerRequest(delivery: String) =
        """{"name":"Beatriz Dias","email":"beatriz@brasa27.example","password":"costela na brasa","refreshTokenDelivery":"$delivery"}"""

    protected fun RestTestClient.ResponseSpec.json(schemaName: String, expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody!!
        ClientContract.assertFollows(schemaName, body)
        return jsonMapper.readTree(body)
    }

    protected fun RestTestClient.ResponseSpec.setCookies(): List<String> =
        returnResult(String::class.java).responseHeaders[HttpHeaders.SET_COOKIE].orEmpty()
}

fun HttpExchange.respondWithSession(status: Int = 200, refreshToken: String = NEXT_REFRESH_TOKEN) =
    respond(status, """{"accessToken":"$ACCESS_TOKEN","expiresInSeconds":900,"refreshToken":"$refreshToken"}""")

fun HttpExchange.respondWithProblem(status: Int, code: String) =
    respond(status, """{"status":$status,"title":"Refused","code":"$code"}""", "application/problem+json")

fun HttpExchange.respondWithAccount(id: String = "user-1") =
    respond(200, """{"id":"$id","name":"Beatriz Dias","email":"beatriz@example.com","stores":[]}""")
