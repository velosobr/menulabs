package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.accounts.PASSWORD
import io.github.velosobr.menulabs.accounts.StoreMemberRepository
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode
import java.util.UUID

class OrderRecordTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `an order of the storefront starts its record with the customer`() {
        val order = placeOrder()

        val expected = """
            [{"at":${order["placedAt"]},"actor":"CUSTOMER","actorName":null,"previousOrderStatus":null,"orderStatus":"RECEIVED",
              "previousPaymentStatus":null,"paymentStatus":null,"reason":null}]
        """
        assertEquals(parse(expected), order["events"])
        assertEquals(order["events"], queue().single()["events"])
    }

    @Test
    fun `a manual order records the member who registered it`() {
        val order = registerOrder().json(expectedStatus = 201)

        val expected = """
            [{"at":${order["placedAt"]},"actor":"MEMBER","actorName":"Marina Teste","previousOrderStatus":null,"orderStatus":"RECEIVED",
              "previousPaymentStatus":null,"paymentStatus":null,"reason":null},
             {"at":${order["placedAt"]},"actor":"MEMBER","actorName":"Marina Teste","previousOrderStatus":"RECEIVED","orderStatus":"ACCEPTED",
              "previousPaymentStatus":null,"paymentStatus":null,"reason":null}]
        """
        assertEquals(parse(expected), order["events"])
    }

    @Test
    fun `the same request sent by another member keeps the first record`() {
        val key = "${UUID.randomUUID()}"
        val first = registerOrder(key = key).json(expectedStatus = 201)

        val again = registerOrder(key = key, token = addMember("Rafael Torres")).json(expectedStatus = 201)

        assertEquals(first["events"], again["events"])
        assertEquals(listOf("Marina Teste", "Marina Teste"), again["events"].texts("actorName"))
    }

    @Test
    fun `the record stays after the account is deleted, without the name`() {
        registerOrder().expectStatus().isCreated
        val owner = accountIdOf(ownerToken)
        ownerToken = addMember("Rafael Torres")

        postgres.ownerDataSource().use { JdbcTemplate(it).update("DELETE FROM accounts.users WHERE id = ?", owner) }

        val events = queue().single()["events"]
        assertEquals(listOf("MEMBER", "MEMBER"), events.texts("actor"))
        assertTrue(events.values().all { it["actorName"].isNull }) { "$events" }
    }

    @ParameterizedTest
    @CsvSource(
        "MEMBER, false, ACCEPTED, order_events_actor_check",
        "CUSTOMER, true, ACCEPTED, order_events_actor_check",
        "CUSTOMER, false, REJECTED, order_events_reason_check",
    )
    fun `the database refuses an incomplete event`(actor: String, withAccount: Boolean, status: String, constraint: String) {
        val order = placeOrder()

        val refused = assertThrows(DataAccessException::class.java) {
            storeTransactions.inStore(StoreId(store)) {
                jdbcClient.sql(
                    """
                    INSERT INTO orders.order_events (store_id, order_id, position, occurred_at, actor, account_id, to_status)
                    VALUES (?, ?, 99, now(), ?, ?, ?)
                    """,
                )
                    .param(store)
                    .param(UUID.fromString(order["id"].asString()))
                    .param(actor)
                    .param(UUID.randomUUID().takeIf { withAccount })
                    .param(status)
                    .update()
            }
        }

        assertTrue(constraint in refused.message.orEmpty()) { "$refused" }
    }

    @ParameterizedTest
    @ValueSource(strings = ["UPDATE orders.order_events SET actor = 'UNKNOWN'", "DELETE FROM orders.order_events"])
    fun `the application cannot change the record`(attack: String) {
        placeOrder()

        val refused = assertThrows(DataAccessException::class.java) {
            storeTransactions.inStore(StoreId(store)) { jdbcClient.sql(attack).update() }
        }

        assertTrue("permission denied" in refused.message.orEmpty()) { "$refused" }
    }

    private fun queue(): List<JsonNode> = get("queue").json(expectedStatus = 200)["orders"].values().toList()

    private fun registerOrder(key: String = "${UUID.randomUUID()}", token: String = ownerToken) =
        client.post().uri("/stores/$store/manual-orders").contentType(MediaType.APPLICATION_JSON)
            .headers {
                it.setBearerAuth(token)
                it.set("Idempotency-Key", key)
            }
            .body(orderRequest()).exchange()

    private fun addMember(name: String): String {
        val session = client.post().uri("/auth/registrations").contentType(MediaType.APPLICATION_JSON)
            .body("""{"name":"$name","email":"${UUID.randomUUID()}@example.com","password":"$PASSWORD"}""")
            .exchange().json(expectedStatus = 201)
        val token = session["accessToken"].asString()
        storeMemberRepository.insertOwner(UserId(accountIdOf(token)), StoreId(store))
        return token
    }
}
