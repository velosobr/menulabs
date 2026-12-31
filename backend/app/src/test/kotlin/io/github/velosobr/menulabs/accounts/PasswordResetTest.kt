package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.ownerDataSource
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.Base64
import java.util.HexFormat
import java.util.concurrent.Callable
import java.util.concurrent.Executors

private const val NEW_PASSWORD = "costela na brasa"

class PasswordResetTest : AccountsTest() {

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `the link changes the password`() {
        openSession()

        assertNull(reset(newLink()).expectStatus().isNoContent.returnResult(String::class.java).responseBody)

        signIn(password = NEW_PASSWORD).expectStatus().isOk
        assertCode("INVALID_CREDENTIALS", 422, signIn())
    }

    @Test
    fun `a link works once`() {
        openSession()
        val token = newLink()
        reset(token).expectStatus().isNoContent

        assertInvalid(reset(token, "outra senha boa"))

        signIn(password = NEW_PASSWORD).expectStatus().isOk
    }

    @Test
    fun `a link used twice at the same time changes the password once`() {
        openSession()
        val token = newLink()

        val statuses = holdAccountUntilAllWait(List(4) { index -> { reset(token, "$NEW_PASSWORD $index") } })

        assertEquals(listOf(204, 422, 422, 422), statuses.sorted())
        signIn(password = "$NEW_PASSWORD ${statuses.indexOf(204)}").expectStatus().isOk
    }

    @Test
    fun `an expired link changes nothing`() {
        openSession()
        val token = newLink()
        postgres.ownerDataSource().use {
            JdbcTemplate(it).update("UPDATE accounts.password_reset_tokens SET expires_at = now() WHERE user_id = (SELECT id FROM accounts.users WHERE email = ?)", email)
        }

        assertInvalid(reset(token))

        signIn().expectStatus().isOk
    }

    @Test
    fun `an unknown or changed link changes nothing`() {
        openSession()
        val token = newLink()

        listOf("mlp_unknown", "${token}x", token.removePrefix("mlp_"), openSession(email = "other-$email").refreshToken)
            .forEach { assertInvalid(reset(it)) }

        signIn().expectStatus().isOk
    }

    @Test
    fun `an older link still works, and then none does`() {
        openSession()
        val first = newLink()
        val second = newLink()

        reset(first).expectStatus().isNoContent

        assertInvalid(reset(second))
    }

    @Test
    fun `a refused password does not use up the link`() {
        openSession()
        val token = newLink()

        listOf("12345678", email).forEach { password ->
            val error = reset(token, password).json(expectedStatus = 400)["errors"][0]
            assertEquals("PASSWORD_TOO_COMMON", error["code"].asString())
            assertEquals("newPassword", error["path"].asString())
        }
        reset(token, "curta").expectStatus().isBadRequest

        reset(token).expectStatus().isNoContent
    }

    @Test
    fun `what is stored does not change a password`() {
        openSession()
        newLink()
        val stored = jdbcClient.sql("SELECT token_hash FROM accounts.password_reset_tokens WHERE user_id = (SELECT id FROM accounts.users WHERE email = ?)")
            .param(email).query(ByteArray::class.java).single()

        listOf(HexFormat.of().formatHex(stored), Base64.getUrlEncoder().withoutPadding().encodeToString(stored), String(stored, Charsets.ISO_8859_1).filter { it in ' '..'~' && it !in "\"\\" })
            .flatMap { listOf(it, "mlp_$it") }
            .forEach { assertInvalid(reset(it.ifBlank { "empty" })) }

        signIn().expectStatus().isOk
    }

    @Test
    fun `every session of the account ends, and only of that account`() {
        val phone = openSession()
        val counter = signIn().json(expectedStatus = 200)
        val otherAccount = openSession(email = "other-$email")

        reset(newLink()).expectStatus().isNoContent

        listOf(phone, counter).forEach { session ->
            assertCode("UNAUTHORIZED", 401, getAccount(session.accessToken))
            assertCode("UNAUTHORIZED", 401, post("/auth/refresh", """{"refreshToken":"${session.refreshToken}"}"""))
        }
        getAccount(otherAccount.accessToken).expectStatus().isOk
    }

    @Test
    fun `a sign-in with the old password does not survive a change in the middle of it`() {
        openSession()

        val statuses = holdAccountUntilAllWait(listOf { signIn() }) { database ->
            database.update("UPDATE accounts.users SET password_hash = 'changed' WHERE email = ?", email)
        }

        assertEquals(listOf(422), statuses)
    }

    /** Sends the requests together, and lets them go on only when all of them wait for the account. */
    private fun holdAccountUntilAllWait(
        requests: List<() -> RestTestClient.ResponseSpec>,
        change: (JdbcTemplate) -> Unit = {},
    ): List<Int> = postgres.ownerDataSource().use { dataSource ->
        val database = JdbcTemplate(dataSource)
        dataSource.connection.autoCommit = false
        database.queryForList("SELECT id FROM accounts.users WHERE email = ? FOR UPDATE", email)
        change(database)
        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val answers = requests.map { request -> executor.submit(Callable { request().returnResult(String::class.java).status.value() }) }
            try {
                await().until { database.queryForObject("SELECT count(*) FROM pg_locks WHERE NOT granted", Int::class.java)!! >= requests.size }
            } finally {
                dataSource.connection.commit()
            }
            answers.map { it.get() }
        }
    }

    private fun newLink(): String {
        val previous = inbox.emailsTo(email).size
        post("/auth/password-reset-requests", """{"email":"$email"}""").expectStatus().isAccepted
        return inbox.awaitEmails(email, previous + 1).last().resetToken
    }

    private fun reset(token: String, newPassword: String = NEW_PASSWORD): RestTestClient.ResponseSpec =
        post("/auth/password-resets", """{"token":"$token","newPassword":"$newPassword"}""")

    private fun assertInvalid(response: RestTestClient.ResponseSpec) = assertCode("RESET_TOKEN_INVALID", 422, response)

    private fun assertCode(code: String, status: Int, response: RestTestClient.ResponseSpec) {
        assertEquals(code, response.json(status)["code"].asString())
    }
}
