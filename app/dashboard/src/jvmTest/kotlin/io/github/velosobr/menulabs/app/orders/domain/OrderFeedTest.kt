package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.virtualClock
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource

private object NoSpread : Random() {
    override fun nextBits(bitCount: Int) = 0
    override fun nextDouble(from: Double, until: Double) = from
}

private object LargestSpread : Random() {
    override fun nextBits(bitCount: Int) = 0
    override fun nextDouble(from: Double, until: Double) = until
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrderFeedTest {

    @Test
    fun `shows the queue and then each new order, from the newest`() = feedTest {
        server.save(orderOf(1), orderOf(2))
        follow()
        assertEquals(listOf(2, 1), numbers)

        server.save(orderOf(3))
        pass(0.seconds)

        assertEquals(listOf(3, 2, 1), numbers)
    }

    @Test
    fun `receives every order that arrived while disconnected`() = feedTest {
        server.save(orderOf(1))
        follow()

        server.refuse(ApiError.NETWORK)
        server.save(orderOf(2), orderOf(3))
        pass(10.seconds)
        assertEquals(listOf(1), numbers)

        server.accept()
        pass(16.seconds)
        assertEquals(listOf(3, 2, 1), numbers)
        assertEquals(1, server.requests.count { it.cursor == null })
    }

    @Test
    fun `loses no order when each one arrives with a new drop`() = feedTest {
        follow()

        for (number in 1..20) {
            server.save(orderOf(number))
            if (number % 2 == 0) pass(0.seconds)
            server.dropConnections()
            pass(1.seconds)
        }
        pass(16.seconds)

        assertEquals((20 downTo 1).toList(), numbers)
    }

    @Test
    fun `keeps one order when the same change comes twice`() = feedTest {
        server.save(orderOf(1))
        follow()

        server.save(orderOf(1), orderOf(2), orderOf(2))
        pass(0.seconds)

        assertEquals(listOf(2, 1), numbers)
    }

    @Test
    fun `an older version never replaces a newer one`() = feedTest {
        server.save(orderOf(1, version = 2, status = OrderStatus.ACCEPTED))
        follow()

        server.save(orderOf(1, version = 1))
        pass(0.seconds)

        assertEquals(OrderStatus.ACCEPTED, following.orders.single().status)
    }

    @Test
    fun `a finished order leaves, and an old change does not bring it back`() = feedTest {
        server.save(orderOf(1), orderOf(2))
        follow()

        server.save(orderOf(1, version = 5, status = OrderStatus.COMPLETED, isOpen = false), orderOf(1, version = 4))
        pass(0.seconds)

        assertEquals(listOf(2), numbers)
    }

    @Test
    fun `keeps nothing about the customer of a finished order`() = feedTest {
        server.save(orderOf(1), orderOf(2))
        follow()
        server.save(orderOf(2, version = 2, isOpen = false))
        pass(0.seconds)

        val kept = OrderFeed::class.java.declaredFields.onEach { it.isAccessible = true }.map { it.get(feed) }
            .filterIsInstance<Map<*, *>>().flatMap { it.values }.filterIsInstance<Order>()
        assertEquals(listOf(1), kept.map { it.number })
    }

    @Test
    fun `an expired cursor loads the queue again and continues from it`() = feedTest {
        server.save(orderOf(1))
        follow()
        server.save(orderOf(2))
        pass(0.seconds)
        server.refuse(ApiError.NETWORK)
        server.save(orderOf(1, version = 2, status = OrderStatus.COMPLETED, isOpen = false), orderOf(3))
        server.forgetChanges()
        pass(0.5.seconds)

        server.accept()
        pass(0.5.seconds)
        assertEquals(listOf(3, 2), numbers)

        server.save(orderOf(4))
        pass(0.seconds)
        assertEquals(listOf(4, 3, 2), numbers)
        assertEquals(listOf(null, "1", "2", null, "4"), server.requests.map { it.cursor })
    }

    @ParameterizedTest
    @EnumSource(ApiError::class, names = ["CURSOR_EXPIRED", "INVALID_RESPONSE"])
    fun `a server that refuses every cursor is not called without a pause`(error: ApiError) = feedTest {
        val source = object : OrderDataSource by server {
            override fun followChanges(storeId: String, cursor: String): Flow<OrderSignal> =
                flowOf(OrderSignal.Alive, OrderSignal.Ended(error))
        }
        follow(source)
        pass(1.minutes)

        assertEquals(listOf(1, 2, 4, 8, 16, 16).map { it.seconds }, server.waits)
    }

    @Test
    fun `an unreadable queue is not requested without a pause`() = feedTest {
        server.refuse(ApiError.INVALID_RESPONSE)
        follow()
        pass(30.seconds)

        assertEquals(listOf(1, 2, 4, 8).map { it.seconds }, server.waits)
    }

    @Test
    fun `an unreadable change is not skipped`() = feedTest {
        follow()
        server.refuse(ApiError.INVALID_RESPONSE)
        server.save(orderOf(1))
        pass(0.seconds)

        server.accept()
        pass(1.seconds)

        assertEquals(listOf(1), numbers)
        assertEquals(listOf(null, "0", null, "1"), server.requests.map { it.cursor })
    }

    @Test
    fun `waits longer after each failure, up to a limit`() = feedTest {
        follow()

        server.refuse(ApiError.SERVICE_UNAVAILABLE)
        pass(2.minutes)

        assertEquals(listOf(1, 2, 4, 8, 16, 16, 16).map { it.seconds }, server.waits.drop(1).take(7))
    }

    @Test
    fun `waits at least what the server asked for`() = feedTest {
        follow()

        server.refuse(ApiError.SERVICE_UNAVAILABLE, retryAfter = 5)
        pass(1.minutes)

        assertEquals(listOf(5, 5, 5, 8, 16).map { it.seconds }, server.waits.drop(1).take(5))
    }

    @Test
    fun `never waits more than 30 seconds`() = feedTest(LargestSpread) {
        follow()

        server.refuse(ApiError.SERVICE_UNAVAILABLE, retryAfter = 3600)
        pass(1.minutes)

        assertEquals(listOf(30, 30).map { it.seconds }, server.waits.drop(1))
    }

    @Test
    fun `spreads the clients that come back together`() {
        val waits = List(50) { ReconnectionDelay(Random(it)).next(atLeast = Duration.ZERO) }

        assertTrue(waits.all { it in 1.seconds..1.25.seconds })
        assertTrue(waits.distinct().size > 40)
    }

    @Test
    fun `the first wait is the one the stream asked for`() = feedTest {
        val source = object : OrderDataSource by server {
            override fun followChanges(storeId: String, cursor: String): Flow<OrderSignal> = flow {
                emit(OrderSignal.RetryTime(3.seconds))
                server.followChanges(storeId, cursor).collect { emit(it) }
            }
        }
        follow(source)
        server.dropConnections()
        pass(1.minutes)

        assertEquals(3.seconds, server.waits[1])
    }

    @Test
    fun `a connection that worked starts the waits again`() = feedTest {
        follow()
        server.refuse(ApiError.NETWORK)
        pass(10.seconds)
        server.accept()
        pass(30.seconds)
        val before = server.requests.size

        server.dropConnections()
        pass(1.seconds)

        assertEquals(before + 1, server.requests.size)
    }

    @Test
    fun `a stream that opens and drops at once does not restart the waits`() = feedTest {
        val source = object : OrderDataSource by server {
            override fun followChanges(storeId: String, cursor: String): Flow<OrderSignal> {
                server.receive(cursor)
                return flowOf(OrderSignal.Alive, OrderSignal.Ended(ApiError.NETWORK))
            }
        }
        follow(source)
        pass(1.minutes)

        assertEquals(listOf(1, 2, 4, 8, 16).map { it.seconds }, server.waits.drop(1).take(5))
    }

    @Test
    fun `tells since when it is disconnected, and keeps the orders`() = feedTest {
        server.save(orderOf(1))
        follow()
        pass(60.seconds)
        server.refuse(ApiError.NETWORK)

        pass(2.9.seconds)
        assertEquals(null, following.disconnectedSince)

        pass(5.seconds)
        assertEquals(OrderFeedState.Following(listOf(orderOf(1)), openingTime + 60.seconds), feed.state.value)

        server.accept()
        pass(16.seconds)
        assertEquals(null, following.disconnectedSince)
    }

    @Test
    fun `a short drop is not announced`() = feedTest {
        follow()

        server.dropConnections()
        repeat(100) {
            pass(0.1.seconds)
            assertEquals(null, following.disconnectedSince)
        }
    }

    @Test
    fun `explains a first load that failed, and opens by itself later`() = feedTest {
        server.save(orderOf(1))
        server.refuse(ApiError.NETWORK)
        follow()
        assertEquals(OrderFeedState.Failed(ApiError.NETWORK), feed.state.value)

        server.accept()
        pass(1.seconds)

        assertEquals(listOf(1), numbers)
    }

    @Test
    fun `the person does not have to wait for the next attempt`() = feedTest {
        server.refuse(ApiError.NETWORK)
        follow()
        pass(16.seconds)
        server.accept()

        feed.retry()
        assertEquals(OrderFeedState.Loading, feed.state.value)
        pass(0.seconds)

        assertEquals(emptyList<Int>(), numbers)
    }

    @ParameterizedTest
    @EnumSource(ApiError::class, names = ["APP_UPDATE_REQUIRED", "UNAUTHORIZED", "FORBIDDEN", "STORE_BLOCKED", "NOT_FOUND"])
    fun `a definitive answer waits for the person`(error: ApiError) = feedTest {
        server.save(orderOf(1))
        follow()
        server.refuse(error)
        pass(10.minutes)
        assertEquals(OrderFeedState.Failed(error), feed.state.value)
        assertEquals(2, server.requests.size)

        server.accept()
        feed.retry()
        pass(0.seconds)

        assertEquals(listOf(1), numbers)
    }

    @ParameterizedTest
    @ValueSource(longs = [6, 3_600])
    fun `comes back with the orders it had and what it missed`(secondsAway: Long) = feedTest {
        server.save(orderOf(1))
        val following = follow()
        following.cancelAndJoin()
        server.save(orderOf(2))
        server.dropConnections()

        pass(secondsAway.seconds)
        assertEquals(listOf(1), numbers)
        assertEquals(2, server.requests.size)

        follow()
        assertEquals(listOf(2, 1), numbers)
        assertEquals("1", server.requests.last().cursor)
    }

    @Test
    fun `coming back without a connection says since when`() = feedTest {
        follow().cancelAndJoin()
        server.refuse(ApiError.NETWORK)
        pass(1.minutes)

        follow()
        pass(4.seconds)

        assertEquals(openingTime, following.disconnectedSince)
    }

    private class FeedTest(val scope: TestScope, private val random: Random) {
        val server = FakeOrderServer(scope.virtualClock)
        lateinit var feed: OrderFeed
        val following get() = feed.state.value as OrderFeedState.Following
        val numbers get() = following.orders.map { it.number }

        fun follow(source: OrderDataSource = server): Job {
            if (!::feed.isInitialized) feed = OrderFeed(source, STORE, scope.virtualClock, random)
            return scope.backgroundScope.launch { feed.follow() }.also { scope.runCurrent() }
        }

        fun pass(time: Duration) {
            scope.advanceTimeBy(time)
            scope.runCurrent()
        }
    }

    private fun feedTest(random: Random = NoSpread, body: suspend FeedTest.() -> Unit) =
        runTest { FeedTest(this, random).body() }
}
