package io.github.velosobr.menulabs.accounts

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.util.Base64
import java.util.HexFormat
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class SessionRenewalTest : AccountsTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `a renewal gives two new tokens`() {
        val first = openSession()

        val second = renewed(first)

        assertNotEquals(first.refreshToken, second.refreshToken)
        assertEquals(900, second["expiresInSeconds"].asInt())
        getAccount(second.accessToken).expectStatus().isOk
        renewed(second)
    }

    @Test
    fun `a renewal ignores the expired access token that comes with it`() {
        val session = openSession()

        renew(session.refreshToken, accessToken = "expired").expectStatus().isOk
    }

    @Test
    fun `a lost answer does not end the session`() {
        val first = openSession()
        val lost = renewed(first)

        val second = renewed(first)
        val third = renewed(second)

        getAccount(third.accessToken).expectStatus().isOk
        assertUnauthorized(renew(lost.refreshToken))
    }

    @Test
    fun `simultaneous renewals with the same token all work`() {
        val session = openSession()

        val renewals = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(4) { executor.submit(Callable { renewed(session) }) }.map { it.get() }
        }

        assertEquals(4, renewals.map { it.refreshToken }.toSet().size)
        renewed(renewals.last())
    }

    @Test
    fun `a token used after its successor ends the session, and only that one`() {
        val copied = openSession()
        val otherDevice = signIn().json(expectedStatus = 200)
        val current = renewed(renewed(copied))

        assertUnauthorized(renew(copied.refreshToken))

        assertUnauthorized(renew(current.refreshToken))
        assertUnauthorized(getAccount(current.accessToken))
        renewed(otherDevice)
    }

    @Test
    fun `the thief and the owner cannot both renew`() {
        val copied = openSession()
        val owner = renewed(copied)
        val thief = renewed(copied)

        renewed(thief)

        assertUnauthorized(renew(owner.refreshToken))
        assertUnauthorized(getAccount(thief.accessToken))
    }

    @Test
    fun `the thief and the owner cannot both renew, even at the same time`() {
        openSession()
        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            repeat(10) {
                val copied = signIn().json(expectedStatus = 200)
                val renewals = listOf(renewed(copied), renewed(copied))
                    .map { executor.submit(Callable { renew(it.refreshToken).returnResult(String::class.java).status.value() }) }

                assertEquals(listOf(200, 401), renewals.map { it.get() }.sorted())
            }
        }
    }

    @Test
    fun `a session ends after 60 days without use, and each renewal starts them again`() {
        val session = openSession()
        assertEquals(60, daysLeft())

        passDays(59)
        val used = renewed(session)
        assertEquals(60, daysLeft())

        passDays(61)
        assertUnauthorized(renew(used.refreshToken))
        assertUnauthorized(getAccount(used.accessToken))
    }

    @Test
    fun `what is stored does not renew a session`() {
        val refreshToken = openSession().refreshToken
        val stored = jdbcClient.sql("SELECT token_hash FROM accounts.refresh_tokens").query(ByteArray::class.java).list().filterNotNull()

        assertFalse(stored.any { String(it).contains(refreshToken) })
        stored.takeLast(3).flatMap { listOf(HexFormat.of().formatHex(it), Base64.getUrlEncoder().withoutPadding().encodeToString(it)) }
            .flatMap { listOf(it, "mlr_$it") }
            .forEach { assertUnauthorized(renew(it)) }
    }

    @Test
    fun `signing out ends the session at once, and only that one`() {
        val session = openSession()
        val otherDevice = signIn().json(expectedStatus = 200)

        signOut(session.refreshToken).expectStatus().isNoContent

        assertUnauthorized(getAccount(session.accessToken))
        assertUnauthorized(renew(session.refreshToken))
        signOut(session.refreshToken).expectStatus().isNoContent
        signOut("mlr_unknown").expectStatus().isNoContent
        getAccount(otherDevice.accessToken).expectStatus().isOk
    }

    private fun renew(refreshToken: String, accessToken: String? = null) =
        post("/auth/refresh", """{"refreshToken":"$refreshToken"}""", accessToken)

    private fun renewed(session: JsonNode): JsonNode = renew(session.refreshToken).json(expectedStatus = 200)

    private fun signOut(refreshToken: String) = post("/auth/sign-out", """{"refreshToken":"$refreshToken"}""")

    private fun assertUnauthorized(response: RestTestClient.ResponseSpec) {
        assertEquals("UNAUTHORIZED", response.json(expectedStatus = 401)["code"].asString())
    }

    private fun daysLeft(): Int = jdbcClient.sql(
        """
        SELECT round(extract(epoch FROM expires_at - now()) / 86400) FROM accounts.sessions s
        JOIN accounts.users u ON u.id = s.user_id WHERE email = ?
        """,
    ).param(email).query(Int::class.java).single()

    private fun passDays(days: Int) {
        jdbcClient.sql(
            "UPDATE accounts.sessions SET expires_at = expires_at - make_interval(days => ?) WHERE user_id = (SELECT id FROM accounts.users WHERE email = ?)",
        ).params(days, email).update()
    }
}
