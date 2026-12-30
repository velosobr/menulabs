package io.github.velosobr.menulabs.database

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.administratorDataSource
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.JdbcTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.postgresql.PostgreSQLContainer

class DatabaseRoleCheckTest : BackendTest() {

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `the user of the application is accepted`() {
        assertDoesNotThrow { checkRoleAfter("SET LOCAL ROLE menulabs_app") }
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "SET LOCAL ROLE postgres_administrator",
            "SET LOCAL ROLE menulabs_owner",
            "ALTER ROLE menulabs_app BYPASSRLS; SET LOCAL ROLE menulabs_app",
            "GRANT menulabs_owner TO menulabs_app WITH INHERIT FALSE; SET LOCAL ROLE menulabs_app",
            "CREATE ROLE auditor BYPASSRLS; GRANT auditor TO menulabs_app; SET LOCAL ROLE menulabs_app",
            "ALTER TABLE sample.accounts OWNER TO menulabs_app; SET LOCAL ROLE menulabs_app",
            "SET LOCAL menulabs.store_id = '5f0c1f0e-0d8c-4c43-9a43-3a4c1f6f7a10'; SET LOCAL ROLE menulabs_app",
        ],
    )
    fun `the application does not start after`(setup: String) {
        assertThrows(IllegalStateException::class.java) { checkRoleAfter(setup) }
    }

    private fun checkRoleAfter(setup: String) {
        postgres.administratorDataSource().use { dataSource ->
            TransactionTemplate(JdbcTransactionManager(dataSource)).execute { transaction ->
                transaction.setRollbackOnly()
                JdbcTemplate(dataSource).execute("CREATE ROLE postgres_administrator SUPERUSER; $setup")
                DatabaseRoleCheck(JdbcClient.create(dataSource)).afterPropertiesSet()
            }
        }
    }
}
