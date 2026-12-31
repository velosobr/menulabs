package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.accounts.TestInbox
import io.github.velosobr.menulabs.accounts.resetToken
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.postgresql.PostgreSQLContainer

class AccountOperationsTest : AdminTest() {

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var accountOperations: AccountOperations

    @Autowired
    private lateinit var transactionManager: PlatformTransactionManager

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `the recovery link goes only to the mailbox, and the operation is recorded`() {
        val accountId = accountId(openSession().accessToken)

        assertNull(sendRecoveryLink(email.uppercase()).expectStatus().isAccepted.returnResult(String::class.java).responseBody)

        val token = inbox.awaitEmails(email).single().resetToken
        post("/auth/password-resets", """{"token":"$token","newPassword":"costela na brasa"}""").expectStatus().isNoContent
        val operation = operationsOn(accountId).single()
        assertEquals(setOf("id", "performedAt", "administratorId", "type", "storeId", "accountId", "reason"), operation.propertyNames().toSet())
        assertEquals("$ADMINISTRATOR_ID", operation["administratorId"].asString())
        assertEquals("RECOVERY_LINK", operation["type"].asString())
    }

    @Test
    fun `an e-mail without an account is not found, and nothing is recorded`() {
        val before = countOperations()

        assertEquals("NOT_FOUND", sendRecoveryLink(email).code(expectedStatus = 404))
        assertEquals("VALIDATION_FAILED", sendRecoveryLink("not an e-mail").code(expectedStatus = 400))

        assertEquals(before, countOperations())
    }

    @Test
    fun `without the record there is no e-mail`() {
        openSession()

        refusingRecords { sendRecoveryLink(email).expectStatus().is5xxServerError }

        inbox.assertNoMoreThan(0, email)
    }

    @Test
    fun `an operation that was undone sends no e-mail`() {
        openSession()

        TransactionTemplate(transactionManager).executeWithoutResult { transaction ->
            accountOperations.sendRecoveryLink(ADMINISTRATOR_ID, email)
            transaction.setRollbackOnly()
        }

        inbox.assertNoMoreThan(0, email)
    }

    private fun sendRecoveryLink(email: String): RestTestClient.ResponseSpec = post("/admin/recovery-links", """{"email":"$email"}""", administrator)

    private fun countOperations(): Int = jdbcClient.sql("SELECT count(*) FROM admin.operations").query(Int::class.java).single()

    private fun refusingRecords(block: () -> Unit) = postgres.refusingRecords(block)
}

internal fun PostgreSQLContainer.refusingRecords(block: () -> Unit) {
    ownerDataSource().use { dataSource ->
        val owner = JdbcTemplate(dataSource)
        owner.execute("REVOKE INSERT ON admin.operations FROM menulabs_app")
        try {
            block()
        } finally {
            owner.execute("GRANT INSERT ON admin.operations TO menulabs_app")
        }
    }
}
