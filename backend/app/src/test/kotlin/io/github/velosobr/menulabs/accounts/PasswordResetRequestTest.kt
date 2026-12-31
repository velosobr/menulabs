package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.ownerDataSource
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Duration
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class PasswordResetRequestTest : AccountsTest() {

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `the owner gets a link to the dashboard`() {
        openSession()

        requestReset(email.uppercase())

        val message = inbox.awaitEmails(email).single()
        val link = "$DASHBOARD_URL/reset-password#token=${message.resetToken}"
        assertTrue(message.resetToken.matches(Regex("mlp_[A-Za-z0-9_-]{43}"))) { message.text }
        assertTrue("href=\"$link\"" in message.html) { message.html }
        listOf(message.text, message.html).forEach { assertTrue("1 hora" in it) { it } }
    }

    @Test
    fun `an e-mail without an account gets the same answer, and no message`() {
        openSession()

        val known = post(PATH, """{"email":"$email"}""").returnResult(String::class.java)
        val unknown = post(PATH, """{"email":"nobody-$email"}""").returnResult(String::class.java)

        assertEquals(202, known.status.value())
        assertNull(known.responseBody)
        assertEquals(known.status, unknown.status)
        assertEquals(known.responseBody, unknown.responseBody)
        assertEquals(known.responseHeaders.headerNames(), unknown.responseHeaders.headerNames())
        inbox.awaitEmails(email)
        inbox.assertNoMoreThan(0, "nobody-$email")
    }

    @Test
    fun `the answer does not wait for the account or for the e-mail server`() {
        openSession()
        val hold = inbox.holdFor(email)

        postgres.ownerDataSource().use { dataSource ->
            val connection = dataSource.connection
            connection.autoCommit = false
            connection.createStatement().use { it.execute("LOCK TABLE accounts.users IN ACCESS EXCLUSIVE MODE") }
            try {
                assertTimeoutPreemptively(Duration.ofSeconds(3)) { requestReset() }
            } finally {
                connection.rollback()
            }
        }
        await().until { inbox.attemptsFor(email) == 1 }
        assertTimeoutPreemptively(Duration.ofSeconds(3)) { requestReset() }

        hold.countDown()
        inbox.awaitEmails(email, count = 2)
    }

    @Test
    fun `many requests at once send three links`() {
        openSession()

        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(12) { executor.submit(Callable { requestReset() }) }.forEach { it.get() }
        }

        assertEquals(3, inbox.awaitEmails(email, count = 3).map { it.resetToken }.toSet().size)
        inbox.assertNoMoreThan(3, email)
    }

    @Test
    fun `a link that expired gives its place to another`() {
        openSession()
        repeat(3) { requestReset() }
        inbox.awaitEmails(email, count = 3)

        postgres.ownerDataSource().use {
            JdbcTemplate(it).update("UPDATE accounts.password_reset_tokens SET expires_at = now() WHERE $OF_ACCOUNT", email)
        }
        requestReset()

        inbox.awaitEmails(email, count = 4)
        assertEquals(1, storedTokens().size)
    }

    @Test
    fun `a link lasts one hour`() {
        openSession()

        requestReset()

        inbox.awaitEmails(email)
        val seconds = jdbcClient.sql("SELECT extract(epoch FROM expires_at - now()) FROM accounts.password_reset_tokens WHERE $OF_ACCOUNT")
            .param(email).query(Double::class.java).single()
        assertTrue(seconds in 3540.0..3600.0) { "$seconds" }
    }

    @Test
    fun `an e-mail that fails once is sent again with the same link`() {
        openSession()
        inbox.failFor(email, times = 1)

        requestReset()

        inbox.awaitEmails(email)
        assertEquals(2, inbox.attemptsFor(email))
        assertEquals(1, storedTokens().size)
    }

    @Test
    fun `an e-mail that keeps failing does not count in the limit`() {
        openSession()
        inbox.failFor(email, times = 9)

        repeat(3) { requestReset() }
        await().until { inbox.attemptsFor(email) == 9 && storedTokens().isEmpty() }
        requestReset()

        inbox.awaitEmails(email)
    }

    @Test
    fun `the message never shows the name that was typed in the registration`() {
        register(name = "Ganhe em golpe.example").expectStatus().isCreated

        requestReset()

        val message = inbox.awaitEmails(email).single()
        listOf(message.subject, message.text, message.html).forEach { assertFalse("golpe" in it) { it } }
    }

    @Test
    fun `what is stored does not contain the link`() {
        openSession()

        requestReset()

        val token = inbox.awaitEmails(email).single().resetToken
        assertFalse(storedTokens().any { token.removePrefix("mlp_") in String(it) })
    }

    @Test
    fun `something that is not an e-mail is refused`() {
        val problem = post(PATH, """{"email":"beatriz"}""").json(expectedStatus = 400)

        assertEquals("email", problem["errors"][0]["path"].asString())
    }

    private fun requestReset(email: String = this.email) {
        post(PATH, """{"email":"$email"}""").expectStatus().isAccepted
    }

    private fun storedTokens(): List<ByteArray> =
        jdbcClient.sql("SELECT token_hash FROM accounts.password_reset_tokens WHERE $OF_ACCOUNT")
            .param(email).query(ByteArray::class.java).list().filterNotNull()

    private companion object {
        const val PATH = "/auth/password-reset-requests"
        const val OF_ACCOUNT = "user_id = (SELECT id FROM accounts.users WHERE email = ?)"
    }
}
