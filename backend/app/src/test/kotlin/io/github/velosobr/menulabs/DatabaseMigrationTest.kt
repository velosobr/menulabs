package io.github.velosobr.menulabs

import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.dao.DuplicateKeyException
import org.springframework.jdbc.core.JdbcTemplate

class DatabaseMigrationTest : BackendTest() {

    @Autowired
    private lateinit var flyway: Flyway

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `migrations are recorded and not applied again`() {
        assertTrue(flyway.info().applied().isNotEmpty())
        assertEquals(0, flyway.migrate().migrationsExecuted)
    }

    @Test
    fun `a failed migration does not show the stored values`() {
        val migrations = JdbcTemplate(requireNotNull(flyway.configuration.dataSource))

        val failure = assertThrows(DuplicateKeyException::class.java) {
            migrations.execute("INSERT INTO sample.accounts (name) VALUES ('Zulmira'), ('Zulmira')")
        }

        assertFalse(failure.mostSpecificCause.message.orEmpty().contains("Zulmira")) { failure.toString() }
    }

    @Test
    fun `a user without grants has no access to the public schema`() {
        assertEquals(false, jdbcTemplate.queryForObject("SELECT has_schema_privilege('public', 'USAGE')", Boolean::class.java))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "SELECT * FROM flyway.flyway_schema_history",
            "CREATE SCHEMA intruder",
            "CREATE TABLE sample.intruder (id int)",
            "CREATE TEMPORARY TABLE intruder (id int)",
            "CREATE ROLE intruder",
            "SET ROLE menulabs_owner",
            "TRUNCATE sample.accounts",
            "ALTER TABLE sample.accounts ADD COLUMN intruder int",
            "DROP TABLE sample.accounts",
            "ALTER TABLE sample.orders DISABLE ROW LEVEL SECURITY",
            "ALTER TABLE sample.orders NO FORCE ROW LEVEL SECURITY",
            "DROP POLICY store_isolation ON sample.orders",
        ],
    )
    fun `the application cannot`(statement: String) {
        val failure = assertThrows(DataAccessException::class.java) { jdbcTemplate.execute(statement) }

        assertTrue(Regex("permission denied|must be owner of").containsMatchIn(failure.mostSpecificCause.message.orEmpty())) {
            failure.toString()
        }
    }
}
