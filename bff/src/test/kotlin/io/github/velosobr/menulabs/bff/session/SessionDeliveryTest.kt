package io.github.velosobr.menulabs.bff.session

import io.github.velosobr.menulabs.bff.respond
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class SessionDeliveryTest : SessionTest() {

    @ParameterizedTest
    @CsvSource("sessions, 200", "registrations, 201")
    fun `the browser receives the refresh token only in the cookie`(path: String, status: Int) {
        answerWithSession(status)

        val answer = postFromDashboard(path, requestTo(path, "COOKIE"))
        val session = answer.json("Session", status)

        assertEquals(ACCESS_TOKEN, session["accessToken"].asString())
        assertEquals(900, session["expiresInSeconds"].asInt())
        assertTrue(session["refreshToken"].isNull)
        assertFalse(session.toString().contains(NEXT_REFRESH_TOKEN))
        assertTrue(answer.setCookies().single().startsWith("$SESSION_COOKIE=$NEXT_REFRESH_TOKEN;"))
    }

    @ParameterizedTest
    @CsvSource("sessions, 200", "registrations, 201")
    fun `the app receives the refresh token only in the body`(path: String, status: Int) {
        answerWithSession(status)

        val answer = post(path, requestTo(path, "BODY"))

        assertEquals(NEXT_REFRESH_TOKEN, answer.json("Session", status)["refreshToken"].asString())
        assertEquals(emptyList<String>(), answer.setCookies())
    }

    @ParameterizedTest
    @ValueSource(strings = ["sessions", "registrations"])
    fun `none of them receives the format of the other`(path: String) {
        val answers = listOf(postFromDashboard(path, requestTo(path, "BODY")), post(path, requestTo(path, "COOKIE")))

        answers.forEach { answer ->
            assertEquals("refreshTokenDelivery", answer.json("Problem", 400)["errors"][0]["path"].asString())
            assertEquals(emptyList<String>(), answer.setCookies())
        }
        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun `the backend receives what the person typed, without the format`() {
        answerWithSession(201)

        post("registrations", registerRequest("BODY"))
        post("sessions", signInRequest("BODY"))

        assertEquals(listOf("/auth/registrations", "/auth/sessions"), backend.requests.map { it.path })
        assertEquals(
            listOf(
                """{"name":"Beatriz Dias","email":"beatriz@brasa27.example","password":"costela na brasa"}""",
                """{"email":"beatriz@brasa27.example","password":"costela na brasa"}""",
            ).map(jsonMapper::readTree),
            backend.requests.map { jsonMapper.readTree(it.body) },
        )
    }

    @Test
    fun `a renewal answers in the format of the question`() {
        answerWithSession()

        val ofBrowser = postFromDashboard("refresh", cookie = REFRESH_TOKEN)
        val ofApp = post("refresh", """{"refreshToken":"$REFRESH_TOKEN"}""")

        assertTrue(ofBrowser.json("Session", 200)["refreshToken"].isNull)
        assertTrue(ofBrowser.setCookies().single().startsWith("$SESSION_COOKIE=$NEXT_REFRESH_TOKEN;"))
        assertEquals(NEXT_REFRESH_TOKEN, ofApp.json("Session", 200)["refreshToken"].asString())
        assertEquals(emptyList<String>(), ofApp.setCookies())
        assertEquals(List(2) { """{"refreshToken":"$REFRESH_TOKEN"}""" }, backend.requests.map { it.body })
    }

    @ParameterizedTest
    @ValueSource(strings = ["refresh", "sign-out"])
    fun `a page cannot send a refresh token in the body, with or without the cookie`(path: String) {
        listOf(REFRESH_TOKEN, null).forEach { cookie ->
            val answer = postFromDashboard(path, """{"refreshToken":"$NEXT_REFRESH_TOKEN"}""", cookie)

            assertEquals("refreshToken", answer.json("Problem", 400)["errors"][0]["path"].asString())
            assertEquals(emptyList<String>(), answer.setCookies())
        }
        assertTrue(backend.requests.isEmpty())
    }

    @ParameterizedTest
    @ValueSource(strings = ["refresh", "sign-out"])
    fun `outside a browser the cookie is worth nothing`(path: String) {
        assertEquals("refreshToken", post(path, "{}", cookie = REFRESH_TOKEN).json("Problem", 400)["errors"][0]["path"].asString())
        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun `the app signs out with the token of the body`() {
        backend.answer = { it.sendResponseHeaders(204, -1) }

        val answer = post("sign-out", """{"refreshToken":"$REFRESH_TOKEN"}""").expectStatus().isNoContent()

        assertEquals("""{"refreshToken":"$REFRESH_TOKEN"}""", backend.requests.single().body)
        assertEquals(emptyList<String>(), answer.setCookies())
    }

    @ParameterizedTest
    @CsvSource("sessions, 422, INVALID_CREDENTIALS", "registrations, 409, EMAIL_UNAVAILABLE", "refresh, 401, UNAUTHORIZED")
    fun `a refusal of the backend reaches the app`(path: String, status: Int, code: String) {
        answerWithProblem(status, code)

        val body = if (path == "refresh") """{"refreshToken":"$REFRESH_TOKEN"}""" else requestTo(path, "BODY")

        assertEquals(code, post(path, body).json("Problem", status)["code"].asString())
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            """password-reset-requests | {"email":"beatriz@brasa27.example"}                          | 202""",
            """password-resets         | {"token":"mlp_example","newPassword":"costela na brasa"} | 204""",
        ],
    )
    fun `recovering the access reaches the backend, and opens no session`(path: String, body: String, status: Int) {
        backend.answer = { it.respond(status) }

        val answer = postFromDashboard(path, body)

        assertNull(answer.expectStatus().isEqualTo(status).expectBody(String::class.java).returnResult().responseBody)
        assertEquals(emptyList<String>(), answer.setCookies())
        assertEquals("/auth/$path", backend.requests.single().path)
        assertEquals(jsonMapper.readTree(body), jsonMapper.readTree(backend.requests.single().body))
    }

    @ParameterizedTest
    @CsvSource("422, RESET_TOKEN_INVALID", "400, VALIDATION_FAILED")
    fun `a link or a password that is refused reaches the dashboard`(status: Int, code: String) {
        answerWithProblem(status, code)

        val answer = postFromDashboard("password-resets", """{"token":"used","newPassword":"costela na brasa"}""")

        assertEquals(code, answer.json("Problem", status)["code"].asString())
    }

    private fun requestTo(path: String, delivery: String) = if (path == "sessions") signInRequest(delivery) else registerRequest(delivery)
}
