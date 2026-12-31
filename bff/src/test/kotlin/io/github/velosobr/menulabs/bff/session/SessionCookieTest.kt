package io.github.velosobr.menulabs.bff.session

import com.sun.net.httpserver.HttpExchange
import io.github.velosobr.menulabs.bff.respond
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.client.RestTestClient

private val rules = setOf("Path=/api/auth", "Secure", "HttpOnly", "SameSite=Strict")

class SessionCookieTest : SessionTest() {

    @Test
    fun `the cookie has every rule, lasts 60 days and is renewed with each token`() {
        answerWithSession()

        val cookies = listOf(postFromDashboard("sessions", signInRequest("COOKIE")), postFromDashboard("refresh", cookie = REFRESH_TOKEN))
            .map { it.setCookies().single() }

        cookies.forEach { assertCookie(it, value = NEXT_REFRESH_TOKEN, maxAge = 5_184_000) }
    }

    @Test
    fun `signing out deletes the cookie, also when there is none`() {
        backend.answer = { it.sendResponseHeaders(204, -1) }

        listOf(REFRESH_TOKEN, null).forEach { cookie ->
            val answer = postFromDashboard("sign-out", cookie = cookie).expectStatus().isNoContent()
            assertCookie(answer.setCookies().single(), value = "", maxAge = 0)
        }

        assertEquals("""{"refreshToken":"$REFRESH_TOKEN"}""", backend.requests.single().body)
    }

    @Test
    fun `a session that ended deletes the cookie`() {
        answerWithProblem(401, "UNAUTHORIZED")

        assertEnded(postFromDashboard("refresh", cookie = REFRESH_TOKEN))
    }

    @Test
    fun `a cookie that is missing or cannot be a token ends the session without asking the backend`() {
        listOf(null, "", "x".repeat(201)).forEach { assertEnded(postFromDashboard("refresh", cookie = it)) }

        assertTrue(backend.requests.isEmpty())
    }

    @ParameterizedTest
    @CsvSource(
        "refresh, 500, 500", "refresh, 502, 503", "refresh, 503, 503", "refresh, 401, 500", "refresh, 429, 500",
        "sign-out, 500, 500", "sign-out, 502, 503", "sign-out, 503, 503",
    )
    fun `a failure keeps the cookie`(path: String, backendStatus: Int, expectedStatus: Int) {
        backend.answer = { it.respond(backendStatus, "<html></html>", "text/html") }

        assertKept(path, expectedStatus)
    }

    @ParameterizedTest
    @ValueSource(strings = ["refresh", "sign-out"])
    fun `a lost connection keeps the cookie`(path: String) {
        backend.answer = HttpExchange::close

        assertKept(path, expectedStatus = 503)
    }

    private fun assertKept(path: String, expectedStatus: Int) {
        val answer = postFromDashboard(path, cookie = REFRESH_TOKEN)

        answer.json("Problem", expectedStatus)
        answer.expectHeader().doesNotExist(HttpHeaders.SET_COOKIE)
    }

    private fun assertEnded(answer: RestTestClient.ResponseSpec) {
        assertEquals("UNAUTHORIZED", answer.json("Problem", 401)["code"].asString())
        assertCookie(answer.setCookies().single(), value = "", maxAge = 0)
    }

    private fun assertCookie(cookie: String, value: String, maxAge: Int) {
        val parts = cookie.split("; ")
        assertEquals("__Secure-menulabs-session=$value", parts.first())
        assertEquals(rules + "Max-Age=$maxAge", parts.drop(1).filterNot { it.startsWith("Expires=") }.toSet())
    }
}
