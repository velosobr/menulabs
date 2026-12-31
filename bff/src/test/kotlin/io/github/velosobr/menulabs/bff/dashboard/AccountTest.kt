package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.DASHBOARD_URL
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import io.github.velosobr.menulabs.bff.session.SessionTest
import io.github.velosobr.menulabs.bff.session.respondWithAccount
import io.github.velosobr.menulabs.bff.session.respondWithProblem
import io.github.velosobr.menulabs.bff.session.respondWithSession
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient

class AccountTest : SessionTest() {

    @Test
    fun `the account comes with the name of each store`() {
        backend.answer = {
            it.respond(
                200,
                """
                {"id":"user-1","name":"Beatriz Dias","email":"beatriz@example.com","stores":[
                 {"id":"${sampleStore.id}","role":"OWNER"},{"id":"store-2","name":"Massa da Praça","role":"OWNER"}]}
                """,
            )
        }

        val account = getAccount().json("Account", 200)

        assertEquals("Beatriz Dias", account["name"].asString())
        assertEquals(listOf(sampleStore.profile.name, "Massa da Praça"), account["stores"].values().map { it["name"].asString() })
        assertEquals("/account", backend.requests.single().path)
    }

    @Test
    fun `an account without a store`() {
        backend.answer = { it.respondWithAccount() }

        assertTrue(getAccount().json("Account", 200)["stores"].isEmpty)
    }

    @Test
    fun `an expired token asks for a renewal`() {
        answerWithProblem(401, "UNAUTHORIZED")

        assertEquals("UNAUTHORIZED", getAccount().json("Problem", 401)["code"].asString())
    }

    @Test
    fun `confirming the password gives a new access token and never a refresh token`() {
        backend.answer = { if (it.requestURI.path == "/account") it.respondWithAccount() else it.respondWithSession() }

        listOf(DASHBOARD_URL, null).forEach { origin ->
            val answer = confirmPassword(origin)
            assertTrue(answer.json("Session", 200)["refreshToken"].isNull)
            assertEquals(emptyList<String>(), answer.setCookies())
        }

        assertEquals("/auth/reauthentication", backend.requests.last().path)
        assertEquals("""{"password":"costela na brasa"}""", backend.requests.last().body)
    }

    @Test
    fun `a wrong password does not end the session`() {
        backend.answer = { if (it.requestURI.path == "/account") it.respondWithAccount() else it.respondWithProblem(422, "INVALID_CREDENTIALS") }

        val answer = confirmPassword(DASHBOARD_URL)

        assertEquals("INVALID_CREDENTIALS", answer.json("Problem", 422)["code"].asString())
        assertEquals(emptyList<String>(), answer.setCookies())
    }

    private fun getAccount(): RestTestClient.ResponseSpec = client.get().uri("/api/account").headers { it.setBearerAuth(ACCESS_TOKEN) }.exchange()

    private fun confirmPassword(origin: String?): RestTestClient.ResponseSpec = client.post().uri("/api/auth/reauthentication")
        .headers { headers ->
            headers.setBearerAuth(ACCESS_TOKEN)
            origin?.let { headers.set(HttpHeaders.ORIGIN, it) }
        }
        .contentType(MediaType.APPLICATION_JSON)
        .body("""{"password":"costela na brasa"}""")
        .exchange()
}
