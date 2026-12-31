package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.StubOrderFeed
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.otherSampleStore
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import io.github.velosobr.menulabs.bff.session.respondWithProblem
import java.time.Duration
import java.util.concurrent.ConcurrentLinkedQueue
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTimeout
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.context.TestContextManager
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.client.RestTestClient

private const val PATH = "/order-changes/stream"

class OrderStreamTest : BffTest() {

    private val feed = StubOrderFeed()

    @BeforeEach
    fun connectFeed() {
        backend.answer = feed
    }

    @Test
    fun `each change reaches the dashboard in the format of the contract`() {
        follow().use { dashboard ->
            repeat(3) {
                feed.placeOrder()
                val change = dashboard.nextChange(timeoutSeconds = 2)

                assertEquals("${it + 1}", change.cursor)
                ClientContract.assertFollows("OrderChange", change.data)
            }
        }
    }

    @Test
    fun `a dashboard that loses the connection receives what it missed, in order`() {
        val last = follow().use { dashboard ->
            feed.placeOrder()
            dashboard.nextChange().cursor
        }
        repeat(3) { feed.placeOrder() }

        follow(cursor = last).use { dashboard ->
            assertEquals(listOf("2", "3", "4"), List(3) { dashboard.nextChange().cursor })
        }
    }

    @Test
    fun `when the backend drops the connection, the dashboard comes back and misses nothing`() {
        val last = follow().use { dashboard ->
            feed.placeOrder()
            val change = dashboard.nextChange()
            feed.dropConnections()
            assertTrue(dashboard.awaitEnd(timeoutSeconds = 2))
            change.cursor
        }
        feed.placeOrder()

        follow(cursor = last).use { assertEquals("2", it.nextChange().cursor) }
    }

    @Test
    fun `while the backend is down the dashboard is told to wait, and comes back later`() {
        backend.answer = { it.respond(503) }
        openRefused(status = 503).expectHeader().valueEquals(HttpHeaders.RETRY_AFTER, "5")
        backend.answer = feed
        feed.placeOrder()

        follow().use { assertEquals("1", it.nextChange().cursor) }
    }

    @Test
    fun `a change that cannot be read ends the stream instead of being skipped`() {
        follow().use { dashboard ->
            feed.placeOrder { """{"cursor":"$it","order":{"id":"unreadable"}}""" }
            feed.placeOrder()

            assertTrue(dashboard.awaitEnd(timeoutSeconds = 5))
            assertTrue(dashboard.hasNoChange())
        }
    }

    @Test
    fun `the order of another store never arrives`() {
        follow().use { dashboard ->
            follow(storeId = otherSampleStore.id).use { otherDashboard ->
                feed.placeOrder(otherSampleStore.id)
                otherDashboard.nextChange()
                Thread.sleep(200)

                assertTrue(dashboard.hasNoChange())
            }
        }
    }

    @Test
    fun `a dashboard without access is refused before the stream opens`() {
        backend.answer = { it.respondWithProblem(401, "UNAUTHORIZED") }
        openRefused(status = 401).expectBody().jsonPath("$.code").isEqualTo("UNAUTHORIZED")

        backend.answer = { it.respondWithProblem(404, "NOT_FOUND") }
        openRefused(status = 404).expectBody().jsonPath("$.code").isEqualTo("NOT_FOUND")
    }

    @Test
    fun `an expired cursor is refused before the stream opens`() {
        backend.answer = { it.respond(410, """{"status":410,"title":"Gone","code":"CURSOR_EXPIRED"}""", "application/problem+json") }

        openRefused(status = 410).expectBody().jsonPath("$.code").isEqualTo("CURSOR_EXPIRED")
    }

    @Test
    fun `an unknown store and a missing cursor are refused without calling the backend`() {
        openRefused(status = 404, storeId = "unknown")
        openRefused(status = 400, query = "").expectBody().jsonPath("$.errors[0].path").isEqualTo("after")

        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun `the last event received is used instead of the first cursor`() {
        repeat(3) { feed.placeOrder() }

        OrderStreamConsumer(baseUrl, sampleStore.id, cursor = "2", query = "?after=0").use {
            assertEquals("3", it.nextChange().cursor)
        }
    }

    @Test
    fun `a dashboard that leaves releases the connection with the backend`() {
        follow().close()

        await().atMost(Duration.ofSeconds(5)).until { feed.openConnections == 0 }
    }

    @Test
    fun `many dashboards that leave at once cause no failure`() {
        val failures = ConcurrentLinkedQueue<Throwable>()
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, ex -> failures += ex }
        try {
            List(150) { follow() }.forEach { it.close() }

            await().atMost(Duration.ofSeconds(10)).until { feed.openConnections == 0 }
            Thread.sleep(Duration.ofSeconds(1))
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(previousHandler)
        }

        assertEquals(emptyList<Throwable>(), failures.toList())
    }

    @Test
    fun `the stream outlives the time limit of the other calls, but not a silent backend`() {
        follow().use { dashboard ->
            assertFalse(dashboard.awaitEnd(timeoutSeconds = 6))
            feed.placeOrder()
            dashboard.nextChange()

            feed.silent = true

            assertFalse(dashboard.awaitEnd(timeoutSeconds = 7))
            assertTrue(dashboard.awaitEnd(timeoutSeconds = 6))
        }
    }

    @Test
    fun `a backend that accepts the connection and says nothing is abandoned`() {
        backend.answer = { Thread.sleep(Duration.ofSeconds(30)) }

        assertTimeout(Duration.ofSeconds(8)) { openRefused(status = 503) }
    }

    private fun follow(storeId: String = sampleStore.id, cursor: String = "0") = OrderStreamConsumer(baseUrl, storeId, cursor)

    private fun openRefused(status: Int, storeId: String = sampleStore.id, query: String = "?after=0"): RestTestClient.ResponseSpec =
        client.get().uri("/api/stores/$storeId$PATH$query").headers { it.setBearerAuth(ACCESS_TOKEN) }.accept(MediaType.TEXT_EVENT_STREAM).exchange()
            .expectStatus().isEqualTo(status)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
}

@TestPropertySource(properties = ["menulabs.test.context=shutdown"])
class ContextToShutDown : BffTest() {

    fun followOrders(): OrderStreamConsumer {
        backend.answer = StubOrderFeed()
        return OrderStreamConsumer(baseUrl, sampleStore.id, cursor = "0")
    }
}

class OrderStreamShutdownTest {

    @Test
    fun `an open stream does not delay the shutdown`() {
        val test = ContextToShutDown()
        val manager = TestContextManager(ContextToShutDown::class.java).apply { prepareTestInstance(test) }

        test.followOrders().use { dashboard ->
            assertTimeout(Duration.ofSeconds(15)) { (manager.testContext.applicationContext as ConfigurableApplicationContext).close() }

            assertTrue(dashboard.awaitEnd(timeoutSeconds = 1))
        }
    }
}
