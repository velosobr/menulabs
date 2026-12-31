package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.virtualClock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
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
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersViewModelTest {

    private lateinit var server: FakeOrderServer
    private lateinit var viewModel: OrdersViewModel

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `does not call the server while nobody is looking`() = viewModelTest {
        advanceTimeBy(1.minutes)

        assertEquals(0, server.requests.size)
    }

    @Test
    fun `turning the device keeps the same connection`() = viewModelTest {
        look().cancelAndJoin()
        advanceTimeBy(4.seconds)
        look()
        advanceTimeBy(1.minutes)

        assertEquals(listOf(null, "0"), server.requests.map { it.cursor })
    }

    @Test
    fun `closes the connection in the background, and comes back with the old list and what it missed`() = viewModelTest {
        server.save(orderOf(1))
        look().cancelAndJoin()
        advanceTimeBy(6.seconds)
        server.save(orderOf(2))
        server.dropConnections()
        advanceTimeBy(10.minutes)
        assertEquals(listOf(1), numbers)
        assertEquals(2, server.requests.size)

        look()

        assertEquals(listOf(2, 1), numbers)
        assertEquals(listOf(null, "1", "1"), server.requests.map { it.cursor })
    }

    @Test
    fun `the time keeps moving while the list is open`() = viewModelTest {
        look()
        advanceTimeBy(61.seconds)

        assertEquals(openingTime + 60.seconds, viewModel.state.value.now)
    }

    @Test
    fun `tries again when the person asks`() = viewModelTest {
        server.refuse(ApiError.NOT_FOUND)
        look()
        assertEquals(OrderFeedState.Failed(ApiError.NOT_FOUND), viewModel.state.value.feed)

        server.accept()
        viewModel.onAction(OrdersAction.OnRetryClick)
        runCurrent()

        assertEquals(emptyList<Int>(), numbers)
    }

    private val numbers get() = (viewModel.state.value.feed as OrderFeedState.Following).orders.map { it.number }

    private fun TestScope.look(): Job = backgroundScope.launch { viewModel.state.collect {} }.also { runCurrent() }

    private fun viewModelTest(body: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        server = FakeOrderServer(virtualClock)
        viewModel = OrdersViewModel(OrderFeed(server, STORE, virtualClock), SeenOrders(), FakeAlertSound(), virtualClock)
        try {
            body()
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
