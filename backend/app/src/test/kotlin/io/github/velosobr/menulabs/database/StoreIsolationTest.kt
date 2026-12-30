package io.github.velosobr.menulabs.database

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.testcontainers.postgresql.PostgreSQLContainer
import java.nio.charset.StandardCharsets
import java.sql.SQLException
import java.util.UUID

private const val INSUFFICIENT_PRIVILEGE = "42501"

class StoreIsolationTest : BackendTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    private val attacker = StoreId(UUID.randomUUID())
    private val victim = StoreId(UUID.randomUUID())

    @BeforeEach
    fun createRowsInBothStores() {
        val samples = PathMatchingResourcePatternResolver().getResources("classpath*:store-isolation/*.sql")
            .map { it.getContentAsString(StandardCharsets.UTF_8) }
        listOf(attacker, victim).forEach { store ->
            storeTransactions.inStore(store) { samples.forEach(jdbcTemplate::execute) }
        }
    }

    @TestFactory
    fun `attack on`(): List<DynamicTest> = jdbcClient.storeTables().flatMap { table ->
        listOf(
            attack(table, "read without a filter") {
                assertEquals(listOf(attacker.value), storesIn(table)) { "Insert a row of $table in store-isolation" }
            },
            attack(table, "read with a filter for the other store") {
                assertEquals(emptyList<UUID>(), storesIn("$table WHERE store_id = '${victim.value}' OR store_id <> '${attacker.value}'"))
            },
            attack(table, "update the other store") {
                assertRefused("UPDATE $table SET store_id = '${attacker.value}' WHERE store_id = '${victim.value}'")
            },
            attack(table, "delete from the other store") {
                assertRefused("DELETE FROM $table WHERE store_id = '${victim.value}'")
            },
            attack(table, "move a row to the other store") {
                assertRefused("UPDATE $table SET store_id = '${victim.value}'")
            },
            attack(table, "insert in the other store") {
                assertRefused(
                    "INSERT INTO $table SELECT (jsonb_populate_record(own, jsonb_build_object('store_id', '${victim.value}'))).* FROM $table own",
                )
            },
            attack(table, "read without a store") {
                assertThrows(DataAccessException::class.java) { jdbcTemplate.queryForList("SELECT * FROM $table") }
            },
        )
    }

    @Test
    fun `an ID of the other store looks like an ID that does not exist`() {
        val victimOrder = storeTransactions.inStore(victim) { jdbcClient.sql("SELECT id FROM sample.orders").query(UUID::class.java).single() }

        val (existing, unknown) = listOf(victimOrder, UUID.randomUUID()).map { orderId ->
            val failure = assertThrows(DataAccessException::class.java) {
                storeTransactions.inStore(attacker) {
                    jdbcTemplate.update(
                        "INSERT INTO sample.order_items (store_id, id, order_id) VALUES (?, gen_random_uuid(), ?)",
                        attacker.value,
                        orderId,
                    )
                }
            }
            failure.message.orEmpty()
        }

        assertTrue(existing.contains("order_items_order_fkey")) { existing }
        assertEquals(unknown, existing)
    }

    @Test
    fun `a view and a function with the privileges of the owner do not open the other store`() {
        postgres.ownerDataSource().use { dataSource ->
            val owner = JdbcTemplate(dataSource)
            owner.execute(
                """
                CREATE VIEW sample.unsafe_view AS SELECT store_id FROM sample.orders;
                GRANT SELECT ON sample.unsafe_view TO menulabs_app;
                CREATE FUNCTION sample.unsafe_function() RETURNS TABLE (store_id uuid) LANGUAGE sql SECURITY DEFINER AS 'SELECT store_id FROM sample.orders';
                """,
            )
            try {
                assertEquals(listOf(attacker.value), storesIn("sample.unsafe_view"))
                assertEquals(listOf(attacker.value), storesIn("sample.unsafe_function()"))
            } finally {
                owner.execute("DROP VIEW sample.unsafe_view; DROP FUNCTION sample.unsafe_function()")
            }
        }
    }

    private fun attack(table: String, name: String, block: () -> Unit) = dynamicTest("$table: $name") {
        val before = rowsOfVictim(table)
        block()
        assertEquals(before, rowsOfVictim(table))
    }

    private fun rowsOfVictim(table: String): List<String> = storeTransactions.inStore(victim) {
        jdbcClient.sql("SELECT t::text FROM $table t ORDER BY 1").query(String::class.java).list().filterNotNull()
    }

    private fun storesIn(source: String): List<UUID> = storeTransactions.inStore(attacker) {
        jdbcClient.sql("SELECT DISTINCT store_id FROM $source").query(UUID::class.java).list().filterNotNull()
    }

    private fun assertRefused(statement: String) {
        try {
            assertEquals(0, storeTransactions.inStore(attacker) { jdbcTemplate.update(statement) })
        } catch (failure: DataAccessException) {
            assertEquals(INSUFFICIENT_PRIVILEGE, (failure.mostSpecificCause as SQLException).sqlState) { failure.toString() }
        }
    }
}
