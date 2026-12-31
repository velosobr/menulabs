package io.github.velosobr.menulabs.app.core.data.session

import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.core.data.createApiClient
import io.github.velosobr.menulabs.app.core.data.requestText
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.github.velosobr.menulabs.app.core.domain.session.SessionState
import io.github.velosobr.menulabs.app.orders.data.KtorOrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderSignal
import io.github.velosobr.menulabs.app.respondJson
import io.github.velosobr.menulabs.app.session.Answer
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.github.velosobr.menulabs.app.session.FakeSessionServer
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

private const val EMAIL = "dono@example.com"
private const val PASSWORD = "example-password"
private const val OTHER_EMAIL = "ana@example.com"
private const val OTHER_PASSWORD = "other-password"

@OptIn(ExperimentalCoroutinesApi::class)
class SessionTest {

    private val store = FakeSecretStore()

    private inner class App(test: TestScope, server: FakeSessionServer) {
        private val dispatcher = StandardTestDispatcher(test.testScheduler)
        val client = createApiClient("https://api.example.com/api", "android/1.4.0", server.engine(dispatcher))
        val session = Session(KtorSessionApi(client), SecretSessionVault(store, dispatcher), CoroutineScope(test.backgroundScope.coroutineContext))
        val signedIn = client.signedInWith(session)

        suspend fun signIn() = assertEquals(ApiResult.Success(Unit), session.signIn(EMAIL, PASSWORD))
        suspend fun request(path: String = "account") = signedIn.requestText(path)
    }

    private fun FakeSessionServer.tokensOf(path: String) = requests.filter { it.path == path }.map { it.token }

    @Test
    fun `sends the access token only to the routes that need it`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server)

        app.signIn()
        app.request()

        assertEquals(listOf(null), server.tokensOf("/api/auth/sessions"))
        assertEquals(listOf("access-1"), server.tokensOf("/api/account"))
        assertEquals("""{"email":"dono@example.com","password":"example-password","refreshTokenDelivery":"BODY"}""", server.requests.first().body)
    }

    @Test
    fun `opens again without the password, in the last store`() = runTest {
        val server = FakeSessionServer()
        App(this, server).apply { signIn() }.session.rememberStore("store-1")

        val reopened = App(this, server)

        assertEquals(SessionState.SignedIn(1, "store-1"), reopened.session.state.first { it != SessionState.Opening })
        assertInstanceOf(ApiResult.Success::class.java, reopened.request())
        assertEquals("""{"refreshToken":"refresh-2","storeId":"store-1"}""", store.secret)
    }

    @Test
    fun `stores neither the password nor the access token`() = runTest {
        val app = App(this, FakeSessionServer())

        app.signIn()

        assertEquals("""{"refreshToken":"refresh-1"}""", store.secret)
    }

    @Test
    fun `without a protected storage, works until the app closes`() = runTest {
        store.isAvailable = false
        val server = FakeSessionServer()
        val app = App(this, server)

        app.signIn()
        server.expireAccessTokens()

        assertInstanceOf(ApiResult.Success::class.java, app.request())
        assertNull(store.secret)
        assertEquals(SessionState.SignedOut(isExpired = false), App(this, server).session.state.first { it != SessionState.Opening })
    }

    @Test
    fun `requests refused together wait for the same renewal`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()

        val answers = List(5) { async { app.request() } }.awaitAll()

        assertTrue(answers.all { it is ApiResult.Success })
        assertEquals(1, server.renewals)
        assertEquals(List(5) { "access-1" } + List(5) { "access-2" }, server.tokensOf("/api/account"))
    }

    @Test
    fun `a refusal that arrives late does not renew again`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        val old = (app.session.getAccess() as ApiResult.Success).value
        server.expireAccessTokens()
        app.request()

        val repeated = app.session.renewAccess(old)

        assertEquals("access-2", (repeated as ApiResult.Success).value.token)
        assertEquals(1, server.renewals)
    }

    @Test
    fun `the renewal ends even when the screen that asked for it is gone`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.deliverRenewal = { delay(2.seconds); it }

        val screen = launch { app.request() }
        testScheduler.advanceTimeBy(1.seconds)
        screen.cancel()
        testScheduler.advanceTimeBy(5.seconds)

        assertEquals("""{"refreshToken":"refresh-2"}""", store.secret)
        assertInstanceOf(ApiResult.Success::class.java, app.request())
        assertEquals(1, server.renewals)
    }

    @Test
    fun `a write that was refused is sent again, and only once`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()

        app.signedIn.requestText("stores/store-1/orders") { method = HttpMethod.Post }

        assertEquals(listOf("access-1", "access-2"), server.tokensOf("/api/stores/store-1/orders"))
    }

    @Test
    fun `an answer that was lost does not end the session`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.deliverRenewal = { throw IOException("dropped") }

        assertEquals(ApiResult.Failure(ApiError.NETWORK), app.request())
        assertEquals("""{"refreshToken":"refresh-1"}""", store.secret)
        server.deliverRenewal = { it }

        repeat(3) {
            assertInstanceOf(ApiResult.Success::class.java, app.request())
            server.expireAccessTokens()
        }
        assertEquals(1, server.openSessions)
    }

    @Test
    fun `an app that stopped before storing the new token still opens`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        val stored = store.secret
        server.expireAccessTokens()
        app.request()

        store.secret = stored
        val reopened = App(this, server)

        assertInstanceOf(ApiResult.Success::class.java, reopened.request())
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "500 | ''            | UNKNOWN",
            "502 | <html>        | SERVICE_UNAVAILABLE",
            "503 | <html>        | SERVICE_UNAVAILABLE",
            "429 | <html>        | UNKNOWN",
            "401 | <html>        | UNKNOWN",
            "302 | ''            | UNKNOWN",
            "200 | <html>        | INVALID_RESPONSE",
            "200 | {}            | INVALID_RESPONSE",
        ],
    )
    fun `an answer that is not the end keeps the session`(status: Int, body: String, error: ApiError) = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.interceptRenewal = {
            respond(body, HttpStatusCode.fromValue(status), headersOf("Location", "https://wifi.example.com/login"))
        }

        assertEquals(error, (app.request() as ApiResult.Failure).error)
        assertInstanceOf(SessionState.SignedIn::class.java, app.session.state.value)
        assertEquals(1, server.renewals)

        server.interceptRenewal = null
        assertInstanceOf(ApiResult.Success::class.java, app.request())
    }

    @Test
    fun `says how long the server asked to wait before renewing`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.interceptRenewal = {
            respond(contractExample("problem-service-unavailable").toString(), HttpStatusCode.ServiceUnavailable, headersOf("Retry-After", "7"))
        }

        assertEquals(ApiResult.Failure(ApiError.SERVICE_UNAVAILABLE, 7.seconds), app.request())
    }

    @Test
    fun `does not follow a redirect with the token`() = runTest {
        val redirect: Answer = { respond("", HttpStatusCode.Found, headersOf("Location", "https://wifi.example.com/login")) }
        val server = FakeSessionServer(redirect)
        val app = App(this, server).apply { signIn() }

        assertEquals(ApiResult.Failure(ApiError.UNKNOWN), app.request())
        assertEquals(1, server.tokensOf("/api/account").size)
        assertEquals(emptyList<String?>(), server.tokensOf("/login"))
    }

    @Test
    fun `ends when the server says so, and forgets everything`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.endSessions()

        assertEquals(ApiResult.Failure(ApiError.UNAUTHORIZED), app.request())

        assertEquals(SessionState.SignedOut(isExpired = true), app.session.state.value)
        assertNull(store.secret)
        app.request()
        assertEquals(1, server.renewals)
    }

    @Test
    fun `signs out at once, and tells the server`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }

        app.session.signOut()

        assertEquals(SessionState.SignedOut(isExpired = false), app.session.state.value)
        assertNull(store.secret)
        advanceUntilIdle()
        runCurrent()
        assertEquals(0, server.openSessions)
        assertEquals(ApiResult.Failure(ApiError.UNAUTHORIZED), app.request())
    }

    @Test
    fun `signs out without a connection`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.isUnreachable = true

        app.session.signOut()

        assertNull(store.secret)
        assertEquals(SessionState.SignedOut(isExpired = false), App(this, server).session.state.first { it != SessionState.Opening })
    }

    @Test
    fun `signing out during a renewal does not bring the session back`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.deliverRenewal = { delay(2.seconds); it }
        val request = async { app.request() }
        testScheduler.advanceTimeBy(1.seconds)

        app.session.signOut()

        assertEquals(ApiResult.Failure(ApiError.UNAUTHORIZED), request.await())
        testScheduler.advanceTimeBy(5.seconds)
        assertNull(store.secret)
        assertEquals("""{"refreshToken":"refresh-2"}""", server.requests.last().body)
        assertEquals(0, server.openSessions)
    }

    @Test
    fun `a request of the previous account does not use the new one`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        val old = (app.session.getAccess() as ApiResult.Success).value

        app.session.signOut()
        assertEquals(ApiResult.Success(Unit), app.session.signIn(OTHER_EMAIL, OTHER_PASSWORD))

        assertEquals(ApiResult.Failure(ApiError.UNAUTHORIZED), app.session.renewAccess(old))
        assertEquals(SessionState.SignedIn(2, lastStoreId = null), app.session.state.value)
    }

    @Test
    fun `a wrong password opens nothing`() = runTest {
        val app = App(this, FakeSessionServer())

        assertEquals(ApiResult.Failure(ApiError.INVALID_CREDENTIALS), app.session.signIn(EMAIL, "wrong"))

        assertEquals(SessionState.SignedOut(isExpired = false), app.session.state.value)
        assertNull(store.secret)
    }

    @Test
    fun `the live channel opens with the token, and renews it`() = runTest {
        val streams = mutableListOf<String?>()
        val server = FakeSessionServer {
            streams += it.headers["Authorization"]
            respond(": alive\n\n")
        }
        val app = App(this, server).apply { signIn() }
        val orders = KtorOrderDataSource(app.signedIn)

        assertEquals(listOf(OrderSignal.Alive, OrderSignal.Ended(ApiError.NETWORK)), orders.followChanges("store-1", "c-1").toList())
        server.expireAccessTokens()
        assertEquals(listOf(OrderSignal.Alive, OrderSignal.Ended(ApiError.NETWORK)), orders.followChanges("store-1", "c-1").toList())

        assertEquals(listOf<String?>("Bearer access-1", "Bearer access-2"), streams)
        assertEquals(1, server.renewals)
    }

    @Test
    fun `the live channel waits as long as the renewal asked`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.interceptRenewal = { respondJson(contractExample("problem-service-unavailable"), HttpStatusCode.ServiceUnavailable) }

        val end = KtorOrderDataSource(app.signedIn).followChanges("store-1", "c-1").toList().single()

        assertEquals(OrderSignal.Ended(ApiError.SERVICE_UNAVAILABLE), end)
    }

    @Test
    fun `a server that never answers does not hold the session forever`() = runTest {
        val server = FakeSessionServer()
        val app = App(this, server).apply { signIn() }
        server.expireAccessTokens()
        server.interceptRenewal = { awaitCancellation() }

        assertEquals(ApiResult.Failure(ApiError.NETWORK), app.request())
        testScheduler.advanceTimeBy(20.seconds)
        server.interceptRenewal = null

        assertInstanceOf(ApiResult.Success::class.java, app.request())
    }

    @Test
    fun `no text of an object shows a token or a password`() = runTest {
        val app = App(this, FakeSessionServer()).apply { signIn() }
        val access = (app.session.getAccess() as ApiResult.Success).value

        val texts = listOf(
            access, app.session, app.session.state.value, SignInRequestDto(EMAIL, PASSWORD, "BODY"), RefreshTokenRequestDto("refresh-1"),
            SessionDto("access-1", "refresh-1"), SessionDto("access-1", "refresh-1").toDomain(), StoredSessionDto("refresh-1"),
        ).map { it.toString() }

        assertNotNull(texts)
        assertFalse(texts.any { text -> listOf("access-1", "refresh-1", PASSWORD, EMAIL).any { it in text } }) { texts.toString() }
    }
}
