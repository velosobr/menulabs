package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.SensitiveAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestComponent
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController

@ActiveProfiles("local")
@Import(SensitiveTestController::class)
class ReauthenticationTest : AccountsTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `a password typed now allows a sensitive action`() {
        changeKey(openSession().accessToken).expectStatus().isOk
    }

    @Test
    fun `an old password must be confirmed, and the session stays the same`() {
        val session = sessionWithOldPassword()
        assertCode("REAUTHENTICATION_REQUIRED", 403, changeKey(session.accessToken))

        val confirmed = confirm(session.accessToken, PASSWORD).json(expectedStatus = 200)

        assertTrue(confirmed["refreshToken"].isNull)
        changeKey(confirmed.accessToken).expectStatus().isOk
        changeKey(renewed(session.refreshToken).accessToken).expectStatus().isOk
    }

    @Test
    fun `renewing the token does not confirm the password`() {
        val renewed = renewed(sessionWithOldPassword().refreshToken)

        assertCode("REAUTHENTICATION_REQUIRED", 403, changeKey(renewed.accessToken))
    }

    @Test
    fun `a wrong password confirms nothing and does not end the session`() {
        val session = sessionWithOldPassword()

        assertCode("INVALID_CREDENTIALS", 422, confirm(session.accessToken, "wrong password"))

        assertCode("REAUTHENTICATION_REQUIRED", 403, changeKey(session.accessToken))
        getAccount(session.accessToken).expectStatus().isOk
    }

    @Test
    fun `nothing works without a session, even on a route left open`() {
        assertCode("UNAUTHORIZED", 401, confirm(accessToken = null, PASSWORD))
        assertCode("UNAUTHORIZED", 401, changeKey(accessToken = null))
    }

    private fun sessionWithOldPassword() = openSession().let { session ->
        jdbcClient.sql(
            "UPDATE accounts.sessions SET authenticated_at = now() - interval '6 minutes' WHERE user_id = (SELECT id FROM accounts.users WHERE email = ?)",
        ).param(email).update()
        renewed(session.refreshToken)
    }

    private fun renewed(refreshToken: String) = post("/auth/refresh", """{"refreshToken":"$refreshToken"}""").json(expectedStatus = 200)

    private fun confirm(accessToken: String?, password: String) =
        post("/auth/reauthentication", """{"password":"$password"}""", accessToken)

    private fun changeKey(accessToken: String?) = post("/stores/sensitive-test", "{}", accessToken)

    private fun assertCode(code: String, status: Int, response: RestTestClient.ResponseSpec) {
        assertEquals(code, response.json(status)["code"].asString())
    }
}

@TestComponent
@RestController
class SensitiveTestController {

    @SensitiveAction
    @PostMapping("/stores/sensitive-test")
    fun changeKey() = Unit
}
