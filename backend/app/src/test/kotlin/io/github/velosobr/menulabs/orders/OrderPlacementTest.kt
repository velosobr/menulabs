package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class OrderPlacementTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `an order is saved with the prices of the store`() {
        val order = placeOrder()

        assertEquals("RECEIVED", order["status"].asString())
        assertEquals(1, order["version"].asInt())
        assertEquals(parse("""["ACCEPTED","REJECTED"]"""), order["nextStatuses"])
        assertEquals(
            parse("""{"method":"CASH","status":"PENDING","nextStatuses":["CONFIRMED"],"changeFor":6000,"refundDue":false}"""),
            order["payment"],
        )
        assertEquals(parse("""{"name":"Marina Teste","phone":"+5511900000000"}"""), order["customer"])
        assertEquals(
            parse(
                """
                [{"productName":"X-salada","quantity":2,"unitPrice":2200,"total":4400},
                 {"productName":"Suco de laranja","quantity":1,"unitPrice":800,"total":800}]
                """,
            ),
            order["items"],
        )
        assertEquals(listOf(5200L, 0L, 5200L), listOf("subtotal", "deliveryFee", "total").map { order[it].asLong() })
        assertEquals(listOf(5200L), savedTotals(store))
    }

    @Test
    fun `an order with another total is refused with both values`() {
        val problem = post(orderRequest(expectedTotal = 1)).json(expectedStatus = 422)

        assertEquals("RULE_VIOLATION", problem["code"].asString())
        assertEquals(
            parse("""[{"code":"TOTAL_CHANGED","path":"expectedTotal","params":{"expected":1,"actual":5200}}]"""),
            problem["errors"],
        )
        assertNothingSaved()
    }

    @Test
    fun `every broken rule is listed`() {
        val request = orderRequest(items = """[{"productId":"unknown","quantity":1}]""", payment = """{"method":"PIX"}""", fulfillment = "DELIVERY")

        val codes = post(request).json(expectedStatus = 422)["errors"].texts("code")

        assertEquals(setOf("PRODUCT_UNAVAILABLE", "PAYMENT_METHOD_NOT_AVAILABLE", "FULFILLMENT_NOT_AVAILABLE"), codes.toSet())
        assertNothingSaved()
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "x"])
    fun `an invalid customer is refused`(name: String) {
        val problem = post(orderRequest(name = name, phone = "11900000000")).json(expectedStatus = 400)

        val expected = if (name.isBlank()) setOf("customer.name", "customer.phone") else setOf("customer.phone")
        assertEquals(expected, problem["errors"].texts("path").toSet())
    }

    @Test
    fun `a failure in the middle saves nothing`() {
        postgres.ownerDataSource().use { dataSource ->
            val owner = JdbcTemplate(dataSource)
            owner.execute("ALTER TABLE orders.order_items ADD CONSTRAINT refused_quantity CHECK (quantity <> 13) NOT VALID")
            try {
                post(orderRequest(items = """[{"productId":"x-salada","quantity":13}]""", payment = """{"method":"CARD"}""", expectedTotal = 28600))
                    .expectStatus().isEqualTo(500)
            } finally {
                owner.execute("ALTER TABLE orders.order_items DROP CONSTRAINT refused_quantity")
            }
        }

        assertNothingSaved()
        assertEquals(parse("""{"orders":[],"cursor":"0"}"""), get("queue").json(expectedStatus = 200))
        assertEquals(1, placeOrder()["number"].asInt())
    }

    @Test
    fun `simultaneous orders receive numbers in sequence`() {
        val numbers = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            (1..20).map { executor.submit(Callable { placeOrder()["number"].asInt() }) }.map { it.get() }
        }

        assertEquals((1..20).toList(), numbers.sorted())
        assertEquals(1, placeOrder(otherStore)["number"].asInt())
    }

    private fun assertNothingSaved() = assertEquals(emptyList<Long>(), savedTotals(store))

    private fun savedTotals(storeId: UUID): List<Long> = storeTransactions.inStore(StoreId(storeId)) {
        jdbcClient.sql("SELECT total FROM orders.orders").query(Long::class.java).list().filterNotNull()
    }
}

class OrdersWithoutMenuTest : BackendTest() {

    @Test
    fun `outside the local environment there is nothing to sell yet`() {
        client.post().uri("/stores/${UUID.randomUUID()}/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                """
                {"items":[{"productId":"x-salada","quantity":1}],"fulfillment":"PICKUP","payment":{"method":"CARD"},
                 "expectedTotal":2200,"customer":{"name":"Marina Teste","phone":"+5511900000000"}}
                """,
            )
            .exchange()
            .expectStatus().isEqualTo(422)
            .expectBody().jsonPath("$.errors[?(@.code == 'PRODUCT_UNAVAILABLE')]").exists()
    }
}
