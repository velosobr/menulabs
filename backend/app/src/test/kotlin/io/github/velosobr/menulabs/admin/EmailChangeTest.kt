package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.accounts.TestInbox
import io.github.velosobr.menulabs.accounts.resetToken
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode

private const val NEW_PASSWORD = "costela na brasa"

class EmailChangeTest : AdminTest() {

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    private val newEmail = "new-$email"
    private lateinit var session: JsonNode
    private lateinit var accountId: String

    @BeforeEach
    fun createAccount() {
        session = openSession()
        accountId = accountId(session.accessToken)
    }

    @Test
    fun `the current address is warned, without the new one, and nothing changes yet`() {
        start().expectStatus().isAccepted

        val warning = inbox.awaitEmails(email).single()
        assertEquals("Pediram para trocar o e-mail da sua conta no MenuLabs", warning.subject)
        listOf(warning.text, warning.html).forEach { content ->
            assertTrue("3 dias" in content && "Esqueci minha senha" in content) { content }
            assertFalse(newEmail in content || "Marina" in content) { content }
        }
        assertEquals("EMAIL_CHANGE_TOO_EARLY", finish().code(expectedStatus = 409))
        assertEquals(email, getAccount(session.accessToken).json(expectedStatus = 200)["email"].asString())
        inbox.assertNoMoreThan(0, newEmail)
    }

    @Test
    fun `the wait lasts three days`() {
        start().expectStatus().isAccepted

        wait("2 days 23 hours 59 minutes")
        assertEquals("EMAIL_CHANGE_TOO_EARLY", finish().code(expectedStatus = 409))

        wait("1 minute")
        finish().expectStatus().isNoContent
    }

    @Test
    fun `after the wait, only the new address enters, and what was open ends`() {
        start().expectStatus().isAccepted
        val oldLink = newLink()
        wait("3 days")

        finish().expectStatus().isNoContent

        getAccount(session.accessToken).expectStatus().isUnauthorized
        assertEquals("RESET_TOKEN_INVALID", reset(oldLink).code(expectedStatus = 422))
        assertEquals("INVALID_CREDENTIALS", signIn(email).code(expectedStatus = 422))
        reset(inbox.awaitEmails(newEmail).single().resetToken).expectStatus().isNoContent
        val changed = signIn(newEmail, NEW_PASSWORD).json(expectedStatus = 200)
        assertEquals(accountId, accountId(changed.accessToken))
        assertEquals(listOf("START_EMAIL_CHANGE", "FINISH_EMAIL_CHANGE"), operations())
        assertEquals("NOT_FOUND", finish(newEmail).code(expectedStatus = 404))
    }

    @Test
    fun `a new password set from the current mailbox cancels the change`() {
        start().expectStatus().isAccepted

        reset(newLink()).expectStatus().isNoContent

        wait("3 days")
        assertEquals("NOT_FOUND", finish().code(expectedStatus = 404))
        signIn(email, NEW_PASSWORD).expectStatus().isOk
    }

    @Test
    fun `the administrator cancels the change`() {
        assertEquals("NOT_FOUND", cancel().code(expectedStatus = 404))
        start().expectStatus().isAccepted

        cancel().expectStatus().isNoContent

        wait("3 days")
        assertEquals("NOT_FOUND", finish().code(expectedStatus = 404))
        assertEquals(listOf("START_EMAIL_CHANGE", "CANCEL_EMAIL_CHANGE"), operations())
    }

    @Test
    fun `asking again does not shorten or replace the wait`() {
        start().expectStatus().isAccepted
        wait("1 day")

        assertEquals("EMAIL_CHANGE_PENDING", start("other-$newEmail").code(expectedStatus = 409))

        wait("2 days")
        finish().expectStatus().isNoContent
        inbox.awaitEmails(newEmail)
        assertEquals(1, operations().count { it == "START_EMAIL_CHANGE" })
    }

    @Test
    fun `an address in use is refused, now or at the end`() {
        openSession("used-$email")
        assertEquals("EMAIL_UNAVAILABLE", start("USED-$email").code(expectedStatus = 409))
        assertEquals("EMAIL_UNAVAILABLE", start(email).code(expectedStatus = 409))

        start().expectStatus().isAccepted
        openSession(newEmail)
        wait("3 days")

        assertEquals("EMAIL_UNAVAILABLE", finish().code(expectedStatus = 409))
        getAccount(session.accessToken).expectStatus().isOk
        assertEquals(listOf("START_EMAIL_CHANGE"), operations())
    }

    @Test
    fun `an account that does not exist is not found`() {
        listOf(start(email = "unknown-$email"), finish("unknown-$email"), cancel("unknown-$email"))
            .forEach { assertEquals("NOT_FOUND", it.code(expectedStatus = 404)) }
        assertEquals("VALIDATION_FAILED", start("not an e-mail").code(expectedStatus = 400))
    }

    @Test
    fun `without the record nothing changes`() {
        administrator.let { postgres.refusingRecords { start().expectStatus().is5xxServerError } }

        inbox.assertNoMoreThan(0, email)
        assertEquals("NOT_FOUND", cancel().code(expectedStatus = 404))
    }

    private fun start(newEmail: String = this.newEmail, email: String = this.email): RestTestClient.ResponseSpec =
        post("/admin/email-changes", """{"email":"$email","newEmail":"$newEmail"}""", administrator)

    private fun finish(email: String = this.email): RestTestClient.ResponseSpec =
        post("/admin/email-changes/finish", """{"email":"$email"}""", administrator)

    private fun cancel(email: String = this.email): RestTestClient.ResponseSpec =
        post("/admin/email-changes/cancel", """{"email":"$email"}""", administrator)

    private fun reset(token: String) = post("/auth/password-resets", """{"token":"$token","newPassword":"$NEW_PASSWORD"}""")

    private fun newLink(): String {
        post("/auth/password-reset-requests", """{"email":"$email"}""").expectStatus().isAccepted
        return inbox.awaitEmails(email, count = 2).last().resetToken
    }

    private fun operations(): List<String> = operationsOn(accountId).map { it["type"].asString() }.reversed()

    private fun wait(time: String) {
        postgres.ownerDataSource().use {
            JdbcTemplate(it).update("UPDATE accounts.email_changes SET allowed_at = allowed_at - ?::interval WHERE user_id = ?::uuid", time, accountId)
        }
    }
}
