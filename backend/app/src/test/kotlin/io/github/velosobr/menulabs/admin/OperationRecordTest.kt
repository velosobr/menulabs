package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.IllegalTransactionStateException
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID

class OperationRecordTest : AdminTest() {

    @Autowired
    private lateinit var operationRecord: OperationRecord

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @ParameterizedTest
    @ValueSource(
        strings = [
            "UPDATE admin.operations SET administrator_id = gen_random_uuid()",
            "DELETE FROM admin.operations",
            "TRUNCATE admin.operations",
        ],
    )
    fun `the record never changes`(attack: String) {
        val accountId = sendRecoveryLink()
        val before = operationsOn(accountId)

        val asApplication = assertThrows(DataAccessException::class.java) { jdbcTemplate.execute(attack) }
        val asOwner = postgres.ownerDataSource().use { assertThrows(DataAccessException::class.java) { JdbcTemplate(it).execute(attack) } }

        assertTrue("permission denied" in asApplication.message.orEmpty()) { "$asApplication" }
        assertTrue("never changes" in asOwner.message.orEmpty()) { "$asOwner" }
        assertEquals(1, before.size)
        assertEquals(before, operationsOn(accountId))
    }

    @Test
    fun `an operation cannot be recorded apart from what it did`() {
        assertThrows(IllegalTransactionStateException::class.java) {
            operationRecord.recordOperation(Operation(ADMINISTRATOR_ID, OperationType.RECOVERY_LINK, accountId = UUID.randomUUID()))
        }
    }

    private fun sendRecoveryLink(): String {
        val id = accountId(openSession().accessToken)
        post("/admin/recovery-links", """{"email":"$email"}""", administrator).expectStatus().isAccepted
        return id
    }
}
