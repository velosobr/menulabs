package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.OrderStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

class OrderStatusRaceTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var orderRepository: OrderRepository

    @Autowired
    private lateinit var orderLifecycle: OrderLifecycle

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `accepting and rejecting at the same moment keeps only one of them`() {
        repeat(10) {
            val order = placeOrder()
            val bodies = listOf("""{"status":"ACCEPTED"}""", """{"status":"REJECTED","reason":"STORE_OVERLOADED"}""")

            val answers = together(bodies.map { body -> { statusOf(changeStatus(order, body)) to body } })

            assertEquals(listOf(200, 409), answers.map { it.first }.sorted())
            val winner = parse(answers.single { it.first == 200 }.second)["status"].asString()
            val saved = openOrder(order)
            assertEquals(winner, saved["status"].asString())
            assertEquals(2, saved["events"].size())
        }
    }

    @Test
    fun `the same change sent many times at once is made once`() {
        val order = placeOrder()
        val cursor = cursor().toLong()

        val statuses = together(List(12) { { statusOf(changeStatus(order, """{"status":"ACCEPTED"}""")) } })

        assertEquals(List(12) { 200 }, statuses)
        val saved = openOrder(order)
        assertEquals(2, saved["events"].size())
        assertEquals(2, saved["version"].asInt())
        assertEquals("${cursor + 1}", cursor())
    }

    @Test
    fun `changes and new orders of the same store leave no gap in the cursors`() {
        val orders = List(20) { placeOrder() }
        val changes = orders.map { order -> { statusOf(changeStatus(order, """{"status":"ACCEPTED"}""")) } }
        val placements = List(20) { { statusOf(post(orderRequest())) } }

        val statuses = together(changes + placements)

        assertEquals(List(20) { 200 } + List(20) { 201 }, statuses)
        val cursors = get("order-changes?after=0").json(expectedStatus = 200)["changes"].texts("cursor")
        assertEquals((1..60).map(Int::toString), cursors)
    }

    @Test
    fun `a change that was undone is never announced`() {
        val order = placeOrder()
        val cursor = cursor()
        OrderStreamConsumer(baseUrl, store, cursor, ownerToken).use { consumer ->
            assertThrows(IllegalStateException::class.java) {
                storeTransactions.inStore(StoreId(store)) {
                    val wanted = WantedStatus(OrderStatus.ACCEPTED, cancellation = null, receivesPayment = false)
                    orderLifecycle.changeStatus(StoreId(store), id(order), wanted, accountIdOf(ownerToken))
                    error("rollback")
                }
            }

            assertEquals(order, openOrder(order))
            assertEquals(cursor, cursor())
            val next = placeOrder()
            assertEquals(next["id"], parse(consumer.nextChange().data)["order"]["id"])
        }
    }

    @Test
    fun `a change that waits too long for another one is refused, and can be repeated`() {
        val order = placeOrder()
        val other = placeOrder()
        val body = """{"status":"ACCEPTED"}"""

        storeTransactions.inStore(StoreId(store)) {
            jdbcClient.sql("SET LOCAL idle_in_transaction_session_timeout = '10s'").update()
            orderRepository.lockOrder(StoreId(store), id(order))

            val started = System.nanoTime()
            assertEquals("REQUEST_IN_PROGRESS", changeStatus(order, body).json(expectedStatus = 409)["code"].asString())
            assertTrue(secondsSince(started) in 2.5..4.5)
            val reading = System.nanoTime()
            openOrder(order)
            assertTrue(secondsSince(reading) < 1.5)
            changeStatus(other, body).expectStatus().isOk
        }

        changeStatus(order, body).expectStatus().isOk
    }

    private fun id(order: JsonNode): UUID = UUID.fromString(order["id"].asString())

    private fun secondsSince(start: Long) = (System.nanoTime() - start) / 1_000_000_000.0

    private fun statusOf(answer: RestTestClient.ResponseSpec): Int =
        answer.expectBody(String::class.java).returnResult().status.value()

    private fun <T> together(tasks: List<() -> T>): List<T> {
        val start = CyclicBarrier(tasks.size)
        return Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            tasks.map { task ->
                executor.submit(
                    Callable {
                        start.await()
                        task()
                    },
                )
            }.map { it.get() }
        }
    }
}
