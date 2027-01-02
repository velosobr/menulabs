package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.administratorDataSource
import org.flywaydb.core.Flyway
import org.flywaydb.core.api.configuration.FluentConfiguration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.SingleConnectionDataSource
import org.testcontainers.postgresql.PostgreSQLContainer

private const val LAST_SIMPLE_ORDERS = "20270101060000"
private const val LAST_ORDERS_WITHOUT_RECORD = "20270101210000"

class OrderMigrationTest : BackendTest() {

    @Autowired
    private lateinit var flyway: Flyway

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `the orders that already existed stay, as simple orders of the storefront`() {
        inNewDatabase("old_orders") { owner, migrations ->
            migrations.target(LAST_SIMPLE_ORDERS).load().migrate()
            repeat(3) { owner.execute(simpleOrder(number = it + 1)) }

            migrations.target("latest").load().migrate()

            val saved = owner.queryForList("SELECT source, address, groups::text, variant_name, note, idempotency_key FROM orders.orders JOIN orders.order_items USING (store_id)")
            val expected = mapOf("source" to "STOREFRONT", "address" to null, "groups" to "[]", "variant_name" to null, "note" to null, "idempotency_key" to null)
            assertEquals(List(3) { expected }, saved.map { it.toMap() })
            val codes = owner.queryForList("SELECT tracking_code FROM orders.orders", String::class.java)
            assertEquals(3, codes.toSet().size)
            codes.forEach { assertTrue(Regex("[A-Za-z0-9_-]{22}").matches(checkNotNull(it))) { it.toString() } }
            val found = """
                SELECT count(*) FROM orders.orders JOIN orders.tracking_codes codes
                ON codes.store_id = orders.store_id AND code_hash = sha256(convert_to(tracking_code, 'UTF8'))
            """
            assertEquals(3, owner.queryForObject(found, Int::class.java))
        }
    }

    @Test
    fun `the orders that already existed get a record, without saying who registered the manual ones`() {
        inNewDatabase("orders_without_record") { owner, migrations ->
            migrations.target(LAST_ORDERS_WITHOUT_RECORD).load().migrate()
            owner.execute(orderWithoutRecord(number = 1, source = "STOREFRONT", status = "RECEIVED", version = 1))
            owner.execute(orderWithoutRecord(number = 2, source = "MANUAL", status = "ACCEPTED", version = 2))

            migrations.target("latest").load().migrate()

            val events = owner.queryForList(
                """
                SELECT number, position, actor, account_id, from_status, to_status, occurred_at = placed_at AS at_placement
                FROM orders.order_events JOIN orders.orders ON orders.id = order_id AND orders.store_id = order_events.store_id
                ORDER BY number, position
                """,
            ).map { it.values.toList() }
            assertEquals(
                listOf(
                    listOf(1, 1, "CUSTOMER", null, null, "RECEIVED", true),
                    listOf(2, 1, "UNKNOWN", null, null, "RECEIVED", true),
                    listOf(2, 2, "UNKNOWN", null, "RECEIVED", "ACCEPTED", true),
                ),
                events,
            )
        }
    }

    private fun orderWithoutRecord(number: Int, source: String, status: String, version: Int) = """
        INSERT INTO orders.orders (
            store_id, id, number, version, source, status, fulfillment, placed_at, customer_name, customer_phone,
            currency, subtotal, delivery_fee, total, payment_method, payment_status, tracking_code
        ) VALUES (
            gen_random_uuid(), gen_random_uuid(), $number, $version, '$source', '$status', 'PICKUP', now(), 'Marina Teste', '+5511900000000',
            'BRL', 2200, 0, 2200, 'CARD', 'PENDING', 'code-$number'
        )
    """

    private fun simpleOrder(number: Int) = """
        WITH sample_order AS (
            INSERT INTO orders.orders (
                store_id, id, number, version, status, fulfillment, placed_at, customer_name, customer_phone,
                currency, subtotal, delivery_fee, total, payment_method, payment_status
            ) VALUES (
                gen_random_uuid(), gen_random_uuid(), $number, 1, 'RECEIVED', 'PICKUP', now(), 'Marina Teste', '+5511900000000',
                'BRL', 2200, 0, 2200, 'CARD', 'PENDING'
            ) RETURNING store_id, id
        )
        INSERT INTO orders.order_items (store_id, order_id, position, product_id, product_name, quantity, unit_price, total)
        SELECT store_id, id, 0, 'x-salada', 'X-salada', 1, 2200, 2200 FROM sample_order
    """

    /** The user of the migrations is the owner, and only an administrator reads the orders of every store. */
    private fun inNewDatabase(name: String, block: (JdbcTemplate, FluentConfiguration) -> Unit) {
        postgres.administratorDataSource().use { JdbcTemplate(it).execute("CREATE DATABASE $name OWNER menulabs_owner") }
        val url = postgres.jdbcUrl.replace("/${postgres.databaseName}", "/$name")
        SingleConnectionDataSource(url, postgres.username, postgres.password, true).use { dataSource ->
            val migrations = Flyway.configure().configuration(flyway.configuration).dataSource(url, "menulabs_owner", "owner")
            block(JdbcTemplate(dataSource), migrations)
        }
    }
}
