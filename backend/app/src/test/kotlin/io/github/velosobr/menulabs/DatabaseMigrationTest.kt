package io.github.velosobr.menulabs

import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.annotation.Transactional

class DatabaseMigrationTest : BackendTest() {

    @Autowired
    private lateinit var flyway: Flyway

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `migrations are recorded and not applied again`() {
        val recorded = jdbcTemplate.queryForObject("SELECT count(*) FROM flyway.flyway_schema_history WHERE success", Int::class.java)

        assertTrue(requireNotNull(recorded) > 0)
        assertEquals(0, flyway.migrate().migrationsExecuted)
    }

    @Test
    @Transactional
    fun `a new database user has no access to the public schema`() {
        jdbcTemplate.execute("CREATE TABLE public.sample (id int)")
        jdbcTemplate.execute("GRANT SELECT ON public.sample TO PUBLIC")
        jdbcTemplate.execute("CREATE ROLE newcomer")
        jdbcTemplate.execute("SET LOCAL ROLE newcomer")

        val failure = assertThrows(DataAccessException::class.java) {
            jdbcTemplate.queryForList("SELECT * FROM public.sample")
        }

        assertTrue(failure.mostSpecificCause.message.orEmpty().contains("permission denied for schema public"))
    }
}
