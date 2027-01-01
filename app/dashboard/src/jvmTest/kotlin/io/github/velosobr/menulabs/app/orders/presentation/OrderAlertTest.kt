package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.virtualClock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderAlertTest {

    private val sound = FakeAlertSound()
    private lateinit var server: FakeOrderServer
    private lateinit var viewModel: OrdersViewModel

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `rings for a new order every 4 seconds, until someone opens it`() = alertTest {
        look()
        advanceTimeBy(1.minutes)
        assertEquals(0, sound.plays)

        server.save(orderOf(1))
        runCurrent()
        assertTrue(sound.isPlaying)
        advanceTimeBy(1.hours)
        assertEquals(900, sound.plays)

        open(1)

        assertStaysQuiet()
    }

    @Test
    fun `stops in the middle of the sound`() = alertTest {
        server.save(orderOf(1))
        look()
        advanceTimeBy(1.seconds)
        assertTrue(sound.isPlaying)

        open(1)

        assertFalse(sound.isPlaying)
    }

    @Test
    fun `one sound serves several orders, and only stops after the last one`() = alertTest {
        server.save(orderOf(1), orderOf(2), orderOf(3))
        look()

        open(2)
        assertRings()
        open(1)
        assertRings()
        open(3)
        assertStaysQuiet()

        server.save(orderOf(4))
        assertRings()
    }

    @Test
    fun `stops when another device takes care of the order`() = alertTest {
        server.save(orderOf(1))
        look()
        assertRings()

        server.save(orderOf(1, version = 2, status = OrderStatus.ACCEPTED))
        runCurrent()

        assertStaysQuiet()
    }

    @Test
    fun `only a received order rings`() = alertTest {
        server.save(*OrderStatus.entries.filter { it != OrderStatus.RECEIVED }.map { orderOf(it.ordinal, status = it) }.toTypedArray())
        look()

        assertStaysQuiet()
    }

    @Test
    fun `a change in an order that was seen does not ring`() = alertTest {
        server.save(orderOf(1))
        look()
        open(1)

        server.save(orderOf(1, version = 2))
        runCurrent()

        assertStaysQuiet()
    }

    @Test
    fun `coming back does not ring for what was seen, also with the whole queue loaded again`() = alertTest {
        server.save(orderOf(1))
        look()
        open(1)

        server.dropConnections()
        assertStaysQuiet()
        server.refuse(ApiError.NETWORK)
        advanceTimeBy(10.seconds)
        server.save(orderOf(2, status = OrderStatus.ACCEPTED))
        server.forgetChanges()
        server.accept()
        assertStaysQuiet()
        assertEquals(2, server.requests.count { it.cursor == null })
    }

    @Test
    fun `rings for an order that arrived while the connection was lost`() = alertTest {
        look()
        server.refuse(ApiError.NETWORK)
        server.save(orderOf(1))
        assertStaysQuiet()

        server.accept()
        advanceTimeBy(1.minutes)

        assertRings()
    }

    @Test
    fun `losing the connection does not silence an order that is waiting`() = alertTest {
        server.save(orderOf(1))
        look()

        server.refuse(ApiError.NETWORK)
        advanceTimeBy(5.minutes)

        assertRings()
    }

    @Test
    fun `is quiet at once off the screen, and rings again on return`() = alertTest {
        server.save(orderOf(1))
        look()
        assertRings()

        viewModel.onAction(OrdersAction.OnHidden)
        runCurrent()
        assertStaysQuiet()

        viewModel.onAction(OrdersAction.OnShown)
        assertRings()

        open(1)
        viewModel.onAction(OrdersAction.OnHidden)
        runCurrent()
        viewModel.onAction(OrdersAction.OnShown)
        runCurrent()
        assertStaysQuiet()
    }

    @Test
    fun `is quiet when the queue gives place to an error`() = alertTest {
        server.save(orderOf(1))
        look()
        server.refuse(ApiError.FORBIDDEN)
        advanceTimeBy(10.seconds)
        assertEquals(OrderFeedState.Failed(ApiError.FORBIDDEN), viewModel.state.value.feed)

        assertStaysQuiet()
    }

    @Test
    fun `a sound that returns at once does not repeat faster`() = alertTest(object : AlertSound {
        override suspend fun play() {
            silentPlays++
        }
    }) {
        server.save(orderOf(1))
        look()
        advanceTimeBy(1.minutes)

        assertEquals(15, silentPlays)
    }

    private var silentPlays = 0

    private fun TestScope.open(number: Int) {
        viewModel.onAction(OrdersAction.OnOrderClick("order-$number"))
        runCurrent()
    }

    private fun TestScope.assertRings() {
        val before = sound.plays
        advanceTimeBy(9.seconds)
        assertTrue(sound.plays >= before + 2) { "It rang ${sound.plays - before} times" }
    }

    private fun TestScope.assertStaysQuiet() {
        val before = sound.plays
        assertFalse(sound.isPlaying)
        advanceTimeBy(2.minutes)
        assertEquals(before, sound.plays)
    }

    private fun TestScope.look() {
        backgroundScope.launch { viewModel.state.collect {} }
        viewModel.onAction(OrdersAction.OnShown)
        runCurrent()
    }

    private fun alertTest(alertSound: AlertSound = sound, body: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        server = FakeOrderServer(virtualClock)
        viewModel = OrdersViewModel(OrderFeed(server, STORE, virtualClock), SeenOrders(), alertSound, virtualClock)
        try {
            body()
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
