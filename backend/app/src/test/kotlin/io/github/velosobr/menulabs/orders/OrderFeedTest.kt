package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import tools.jackson.databind.JsonNode
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class OrderFeedTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var orderPlacement: OrderPlacement

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `the queue has the open orders, from the oldest to the newest`() {
        val placed = List(3) { placeOrder() }
        changeOrders("UPDATE orders.orders SET status = 'COMPLETED' WHERE number = 2")

        val queue = get("queue").json(expectedStatus = 200)

        assertEquals(listOf(placed[0], placed[2]), queue["orders"].values().toList())
        assertEquals("3", queue["cursor"].asString())
    }

    @Test
    fun `an order that was paid and then cancelled has a refund due`() {
        placeOrder()
        changeOrders("UPDATE orders.orders SET status = 'CANCELLED', payment_status = 'CONFIRMED'")

        val order = changesAfter("0")["changes"][0]["order"]

        assertEquals(parse("[]"), order["nextStatuses"])
        assertEquals(parse("""["PENDING","REFUNDED"]"""), order["payment"]["nextStatuses"])
        assertEquals(true, order["payment"]["refundDue"].asBoolean())
    }

    @Test
    fun `an order placed after the queue is in the changes since its cursor`() {
        placeOrder()
        val cursor = get("queue").json(expectedStatus = 200)["cursor"].asString()
        val second = placeOrder()

        val changes = changesAfter(cursor)

        assertEquals(listOf(second), changes["changes"].values().map { it["order"] })
        assertEquals(false, changes["hasMore"].asBoolean())
        assertEquals(emptyList<JsonNode>(), changesAfter("2")["changes"].values().toList())
    }

    @Test
    fun `a long absence is recovered in pages`() {
        val order = placeOrder()
        changeOrders(
            """
            INSERT INTO orders.order_changes (store_id, sequence, order_id)
            SELECT store_id, generate_series(2, 150), id FROM orders.orders;
            UPDATE orders.store_counters SET last_change = 150
            """,
        )

        val first = changesAfter("0")
        val second = changesAfter(first["changes"].values().last()["cursor"].asString())

        assertEquals(listOf(true, false), listOf(first, second).map { it["hasMore"].asBoolean() })
        assertEquals((1..150).map(Int::toString), first["changes"].texts("cursor") + second["changes"].texts("cursor"))
        assertEquals(order["id"], second["changes"].values().last()["order"]["id"])
    }

    @Test
    fun `an order that is still being saved is not skipped`() {
        val saved = CountDownLatch(1)
        val mayCommit = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val slow = executor.submit {
                storeTransactions.inStore(StoreId(store)) {
                    orderPlacement.placeOrder(StoreId(store), NewOrder(draft, Customer("Marina Teste", "+5511900000000")), newKey)
                    saved.countDown()
                    mayCommit.await(10, TimeUnit.SECONDS)
                }
            }
            assertTrue(saved.await(10, TimeUnit.SECONDS))
            val fast = executor.submit { placeOrder() }
            Thread.sleep(500)

            val before = changesAfter("0")["changes"].texts("cursor")
            mayCommit.countDown()
            slow.get()
            fast.get()
            val after = changesAfter(before.lastOrNull() ?: "0")["changes"].texts("cursor")

            assertEquals(listOf("1", "2"), before + after)
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["1", "2", "4", "-1", "unknown"])
    fun `a cursor that may hide a change is refused`(cursor: String) {
        repeat(3) { placeOrder() }
        changeOrders("DELETE FROM orders.order_changes WHERE sequence <= 3")

        listOf("order-changes?after=$cursor", "order-changes/stream?after=$cursor").forEach { path ->
            assertEquals("CURSOR_EXPIRED", get(path).json(expectedStatus = 410)["code"].asString())
        }
    }

    @Test
    fun `a gap after the cursor is refused, and the rest is still served`() {
        repeat(3) { placeOrder() }
        changeOrders("DELETE FROM orders.order_changes WHERE sequence = 1")

        assertEquals("CURSOR_EXPIRED", get("order-changes?after=0").json(expectedStatus = 410)["code"].asString())
        assertEquals(listOf("2", "3"), changesAfter("1")["changes"].texts("cursor"))
    }

    @Test
    fun `another store sees nothing, not even that something happened`() {
        placeOrder()

        assertEquals(parse("""{"orders":[],"cursor":"0"}"""), get("queue", otherStore).json(expectedStatus = 200))
        assertEquals(parse("""{"changes":[],"hasMore":false}"""), get("order-changes?after=0", otherStore).json(expectedStatus = 200))
    }

    @Test
    fun `a stream needs a cursor`() {
        assertEquals(listOf("after"), get("order-changes/stream").json(expectedStatus = 400)["errors"].texts("path"))
    }

    private fun changesAfter(cursor: String): JsonNode = get("order-changes?after=$cursor").json(expectedStatus = 200)

    private fun changeOrders(statement: String) {
        storeTransactions.inStore(StoreId(store)) { jdbcClient.sql(statement).update() }
    }
}
