package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTimeout
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.test.context.TestContextManager
import org.springframework.test.context.TestPropertySource
import java.time.Duration
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class OrderStreamTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var orderPlacement: OrderPlacement

    @Autowired
    private lateinit var orderChangeRepository: OrderChangeRepository

    @Test
    fun `an order reaches the open stream without waiting for the next check`() {
        consume(lastEventId = "0").use { consumer ->
            assertTimeout(Duration.ofSeconds(4)) {
                repeat(5) {
                    val order = placeOrder()
                    assertEquals(parse("""{"cursor":"${it + 1}","order":$order}"""), parse(consumer.nextChange().data))
                }
            }
        }
    }

    @Test
    fun `whoever reconnects receives what was missed, in order, and then what is new`() {
        val first = consume(lastEventId = "0").use { consumer ->
            placeOrder()
            consumer.nextChange()
        }
        repeat(3) { placeOrder() }

        consume(lastEventId = first.cursor).use { consumer ->
            assertEquals(listOf("2", "3", "4"), List(3) { consumer.nextChange().cursor })
            placeOrder()
            assertEquals("5", consumer.nextChange().cursor)
        }
    }

    @Test
    fun `nothing is lost when orders arrive together while the connection drops`() {
        val total = 60
        Executors.newFixedThreadPool(6).use { executor ->
            val placed = (1..total).map { executor.submit(Callable { placeOrder()["id"].asString() }) }

            val received = mutableListOf<ReceivedChange>()
            while (received.size < total) {
                consume(lastEventId = received.lastOrNull()?.cursor ?: "0").use { consumer ->
                    repeat(minOf(7, total - received.size)) { received += consumer.nextChange() }
                }
            }

            assertEquals((1..total).map(Int::toString), received.map { it.cursor })
            assertEquals(placed.map { it.get() }.toSet(), received.map { parse(it.data)["order"]["id"].asString() }.toSet())
        }
    }

    @Test
    fun `an order that was undone is never announced`() {
        consume(lastEventId = "0").use { consumer ->
            assertThrows(IllegalStateException::class.java) {
                storeTransactions.inStore(StoreId(store)) {
                    orderPlacement.placeOrder(StoreId(store), NewOrder(draft, Customer("Undone", "+5511900000000")), newKey)
                    error("rollback")
                }
            }
            val order = placeOrder()

            assertEquals(order["id"], parse(consumer.nextChange().data)["order"]["id"])
        }
    }

    @Test
    fun `a change saved by another instance arrives within five seconds`() {
        val orderId = UUID.fromString(placeOrder()["id"].asString())
        consume(lastEventId = "1").use { consumer ->
            storeTransactions.inStore(StoreId(store)) { orderChangeRepository.insertChange(StoreId(store), orderId) }

            assertEquals("2", consumer.nextChange(timeoutSeconds = 5).cursor)
        }
    }

    @Test
    fun `the order of another store never arrives`() {
        consume(lastEventId = "0").use { consumer ->
            placeOrder(otherStore)
            val own = placeOrder()

            assertEquals(own["id"], parse(consumer.nextChange().data)["order"]["id"])
        }
    }

    @Test
    fun `every step of an order reaches the open stream with its record, without waiting for the next check`() {
        val order = placeOrder()
        consume(lastEventId = "1").use { consumer ->
            assertTimeout(Duration.ofSeconds(4)) {
                listOf("ACCEPTED", "PREPARING", "READY").forEachIndexed { index, status ->
                    val changed = moveTo(order, status)
                    val received = parse(consumer.nextChange().data)["order"]

                    assertEquals(changed, received)
                    assertEquals(status, received["status"].asString())
                    assertEquals(index + 2, received["events"].size())
                }
            }
        }
    }

    @Test
    fun `a rejected order reaches the open stream`() {
        val order = placeOrder()
        consume(lastEventId = "1").use { consumer ->
            changeStatus(order, """{"status":"REJECTED","reason":"ITEM_UNAVAILABLE"}""").expectStatus().isOk

            assertEquals("REJECTED", parse(consumer.nextChange().data)["order"]["status"].asString())
        }
    }

    @Test
    fun `asking for the current status again sends nothing`() {
        val order = placeOrder()
        moveTo(order, "ACCEPTED")
        consume(lastEventId = "2").use { consumer ->
            moveTo(order, "ACCEPTED")
            val next = placeOrder()

            val change = consumer.nextChange()
            assertEquals("3", change.cursor)
            assertEquals(next["id"], parse(change.data)["order"]["id"])
        }
    }

    private fun consume(lastEventId: String) = OrderStreamConsumer(baseUrl, store, lastEventId, ownerToken)
}

@TestPropertySource(properties = ["menulabs.test.context=shutdown"])
class ContextToShutDown : OrdersTest() {

    fun followOrders() = OrderStreamConsumer(baseUrl, store, lastEventId = "0", ownerToken)
}

class OrderStreamShutdownTest {

    @Test
    fun `an open stream does not delay the shutdown`() {
        val test = ContextToShutDown()
        val manager = TestContextManager(ContextToShutDown::class.java).apply { prepareTestInstance(test) }
        test.setUpClient()
        test.openStores()

        test.followOrders().use { consumer ->
            assertTimeout(Duration.ofSeconds(15)) { (manager.testContext.applicationContext as ConfigurableApplicationContext).close() }

            assertTrue(consumer.awaitEnd(timeoutSeconds = 1))
        }
    }
}
