package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.after
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.dueRefund
import io.github.velosobr.menulabs.app.orders.movedTo
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.pendingPix
import io.github.velosobr.menulabs.app.orders.request
import io.github.velosobr.menulabs.app.orders.virtualClock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderActionsTest {

    private lateinit var server: FakeOrderServer
    private lateinit var viewModel: OrdersViewModel
    private val failures = mutableListOf<OrderFailure>()
    private val state get() = viewModel.state.value

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a double tap accepts once, and does not start the next step`() = actionsTest(orderOf(1)) {
        tap(1, OrderAction.ACCEPT)
        tap(1, OrderAction.ACCEPT)
        assertEquals(OrderStatus.ACCEPTED, order(1).status)
        tap(1, OrderAction.PREPARE)
        advanceTimeBy(900.milliseconds)
        tap(1, OrderAction.PREPARE)
        assertEquals(OrderAction.ACCEPT, state.sendingOf(order(1)))
        assertEquals(listOf(OrderAction.ACCEPT), sent)

        advanceTimeBy(200.milliseconds)
        assertNull(state.sendingOf(order(1)))
        tap(1, OrderAction.PREPARE)

        assertEquals(listOf(OrderAction.ACCEPT, OrderAction.PREPARE), sent)
        assertEquals(OrderStatus.PREPARING, order(1).status)
    }

    @Test
    fun `a slow answer keeps the order as it was, and waiting`() = actionsTest(orderOf(1)) {
        server.onChange = { delay(5.seconds).let { _ -> ApiResult.Success(server.apply(it)) } }

        tap(1, OrderAction.ACCEPT)
        advanceTimeBy(4.seconds)
        assertEquals(OrderStatus.RECEIVED, order(1).status)
        assertEquals(OrderAction.ACCEPT, state.sendingOf(order(1)))

        advanceTimeBy(2.seconds)
        assertEquals(OrderStatus.ACCEPTED, order(1).status)
        assertNull(state.sendingOf(order(1)))
    }

    @Test
    fun `two orders change at the same time`() = actionsTest(orderOf(1), orderOf(2)) {
        tap(1, OrderAction.ACCEPT)
        tap(2, OrderAction.ACCEPT)

        assertEquals(listOf(OrderStatus.ACCEPTED, OrderStatus.ACCEPTED), listOf(order(1).status, order(2).status))
    }

    @Test
    fun `the Pix waits for the person to confirm`() = actionsTest(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)) {
        tap(1, OrderAction.CONFIRM_PIX)
        assertEquals(1, state.question?.first?.number)
        viewModel.onAction(OrdersAction.OnDismissQuestionClick)
        runCurrent()
        assertNull(state.question)
        assertEquals(emptyList<OrderAction>(), sent)

        tap(1, OrderAction.CONFIRM_PIX)
        viewModel.onAction(OrdersAction.OnConfirmClick(checkNotNull(state.question).second))
        runCurrent()

        assertNull(state.question)
        assertEquals(PaymentStatus.CONFIRMED, order(1).payment.status)
        assertEquals(OrderAction.PREPARE, state.actionOf(order(1)))
    }

    @Test
    fun `a question closes when the order changes somewhere else`() = actionsTest(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)) {
        open(1)
        tap(1, OrderAction.CONFIRM_PIX)

        server.save(order(1).movedTo(OrderStatus.CANCELLED, "João").copy(payment = pendingPix, nextStatuses = listOf(OrderStatus.UNKNOWN)))
        runCurrent()

        assertNull(state.question)
        assertTrue(state.wasChangedElsewhere(order(1)))
    }

    @Test
    fun `a question stays when something else about the order changes`() = actionsTest(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)) {
        tap(1, OrderAction.CONFIRM_PIX)

        server.save(order(1).let { it.copy(version = it.version + 1) })
        runCurrent()

        assertEquals(OrderAction.CONFIRM_PIX, state.question?.second?.action)
    }

    @Test
    fun `a rejection is not sent without a reason`() = actionsTest(orderOf(1)) {
        tap(1, OrderAction.REJECT)
        confirm()
        explain(CancellationReason.OTHER, "  ")
        confirm()
        assertEquals(emptyList<OrderAction>(), sent)
        assertEquals(OrderAction.REJECT, state.question?.second?.action)

        explain(CancellationReason.ITEM_UNAVAILABLE)
        confirm()

        assertEquals(Cancellation(CancellationReason.ITEM_UNAVAILABLE, null), server.changeRequests.single().cancellation)
        assertEquals(emptyList<Order>(), state.orders)
    }

    @Test
    fun `a cancellation that failed is tried again with the same reason`() = actionsTest(orderOf(1, status = OrderStatus.PREPARING)) {
        server.onChange = { ApiResult.Failure(ApiError.NETWORK) }
        tap(1, OrderAction.CANCEL)
        explain(CancellationReason.OTHER, "Acabou o gás")
        confirm()

        server.onChange = { ApiResult.Success(server.apply(it)) }
        viewModel.onAction(OrdersAction.OnConfirmClick(failures.single().request))
        runCurrent()

        assertEquals(List(2) { Cancellation(CancellationReason.OTHER, "Acabou o gás") }, server.changeRequests.map { it.cancellation })
    }

    @Test
    fun `a rejection closes when someone else accepts the order`() = actionsTest(orderOf(1)) {
        open(1)
        tap(1, OrderAction.REJECT)
        explain(CancellationReason.STORE_OVERLOADED)

        server.save(order(1).after(OrderAction.ACCEPT, actor = "João"))
        runCurrent()

        assertNull(state.question)
        assertTrue(state.wasChangedElsewhere(order(1)))
    }

    @Test
    fun `a refund waits for the person to confirm`() = actionsTest(orderOf(1, status = OrderStatus.CANCELLED, payment = dueRefund)) {
        tap(1, OrderAction.MARK_REFUNDED)
        assertEquals(emptyList<OrderAction>(), sent)

        confirm()

        assertEquals(listOf(OrderAction.MARK_REFUNDED), sent)
        assertEquals(emptyList<Order>(), state.orders)
    }

    @Test
    fun `the live channel can bring the change before the answer`() = actionsTest(orderOf(1)) {
        server.onChange = { server.apply(it).let { awaitCancellation() } }

        tap(1, OrderAction.ACCEPT)
        advanceTimeBy(2.seconds)

        assertEquals(OrderStatus.ACCEPTED, order(1).status)
        assertNull(state.sendingOf(order(1)))
        assertEquals(emptyList<OrderFailure>(), failures)
    }

    @Test
    fun `the answer can come before the live channel, and the order appears once`() = actionsTest(orderOf(1)) {
        server.onChange = { ApiResult.Success(server.latest(it.orderId).after(it.action)) }

        tap(1, OrderAction.ACCEPT)
        assertEquals(OrderStatus.ACCEPTED, order(1).status)
        server.apply(orderOf(1).request(OrderAction.ACCEPT))
        runCurrent()

        assertEquals(listOf(1), state.orders.map { it.number })
    }

    @Test
    fun `an open order that someone else changed shows the new state and a notice`() = actionsTest(orderOf(1, status = OrderStatus.ACCEPTED)) {
        open(1)
        server.onChange = {
            ApiResult.Failure(ApiError.ORDER_CONFLICT).also { server.save(server.latest("order-1").movedTo(OrderStatus.CANCELLED, "João").copy(nextStatuses = listOf(OrderStatus.UNKNOWN))) }
        }

        tap(1, OrderAction.PREPARE)

        assertEquals(OrderStatus.CANCELLED, order(1).status)
        assertTrue(state.wasChangedElsewhere(order(1)))
        assertEquals(emptyList<OrderFailure>(), failures)

        viewModel.onAction(OrdersAction.OnCloseOrderClick)
        open(1)
        assertFalse(state.wasChangedElsewhere(order(1)))
    }

    @Test
    fun `an order of the list that someone else changed says who did it`() = actionsTest(orderOf(1)) {
        server.onChange = { ApiResult.Failure(ApiError.ORDER_CONFLICT).also { server.save(server.latest("order-1").movedTo(OrderStatus.REJECTED, "João")) } }

        tap(1, OrderAction.ACCEPT)

        val failure = failures.single()
        assertEquals(OrderFailure.Kind.CHANGED_ELSEWHERE to "João", failure.kind to failure.event?.actor)
        assertFalse(failure.canTryAgain)
        assertEquals(emptyList<Order>(), state.orders)
    }

    @Test
    fun `a change that did not happen can be tried again`() = actionsTest(orderOf(1)) {
        server.onChange = { ApiResult.Failure(ApiError.NETWORK) }
        tap(1, OrderAction.ACCEPT)
        assertEquals(OrderFailure.Kind.NOT_DONE, failures.single().kind)
        assertTrue(failures.single().canTryAgain)
        assertEquals(OrderStatus.RECEIVED, order(1).status)

        server.onChange = { ApiResult.Success(server.apply(it)) }
        viewModel.onAction(OrdersAction.OnConfirmClick(failures.single().request))
        runCurrent()

        assertEquals(OrderStatus.ACCEPTED, order(1).status)
    }

    @Test
    fun `says that it does not know when nobody answers`() = actionsTest(orderOf(1)) {
        server.onChange = { ApiResult.Failure(ApiError.NETWORK) }
        server.canReadOrders = false

        tap(1, OrderAction.ACCEPT)

        assertEquals(OrderFailure.Kind.UNANSWERED, failures.single().kind)
    }

    @Test
    fun `sends nothing without a connection`() = actionsTest(orderOf(1)) {
        server.refuse(ApiError.NETWORK)
        advanceTimeBy(4.seconds)
        assertFalse(state.isConnected)

        tap(1, OrderAction.ACCEPT)

        assertEquals(emptyList<OrderAction>(), sent)
        assertEquals(OrderFailure.Kind.NOT_DONE, failures.single().kind)
    }

    @Test
    fun `an order that the person ended stays open until they leave it`() = actionsTest(orderOf(1, status = OrderStatus.READY), orderOf(2)) {
        open(1)
        tap(1, OrderAction.RECEIVE_AND_COMPLETE)

        assertEquals(listOf(2), state.orders.map { it.number })
        assertEquals(OrderStatus.COMPLETED, state.openOrder?.status)
        assertNull(state.actionOf(checkNotNull(state.openOrder)))

        open(2)
        viewModel.onAction(OrdersAction.OnOrderClick("order-1"))
        runCurrent()
        assertNull(state.openOrder)
    }

    @Test
    fun `an order that someone else ended does not stay`() = actionsTest(orderOf(1, status = OrderStatus.READY), orderOf(2)) {
        open(1)

        server.save(order(1).after(OrderAction.RECEIVE_AND_COMPLETE, actor = "João"))
        runCurrent()

        assertNull(state.openOrder)
    }

    @Test
    fun `offers nothing while the server does not answer to the changes`() = actionsTest(orderOf(1), hasActions = false) {
        assertNull(state.actionOf(order(1)))
        tap(1, OrderAction.ACCEPT)
        assertEquals(emptyList<OrderAction>(), sent)
    }

    private val sent get() = server.changeRequests.map { it.action }

    private fun order(number: Int) = state.orders.single { it.number == number }

    private fun TestScope.open(number: Int) {
        viewModel.onAction(OrdersAction.OnOrderClick("order-$number"))
        runCurrent()
    }

    private fun TestScope.tap(number: Int, action: OrderAction) {
        viewModel.onAction(OrdersAction.OnChangeClick(ChangeRequest("order-$number", number, action)))
        runCurrent()
    }

    private fun TestScope.explain(reason: CancellationReason, text: String? = null) {
        viewModel.onAction(OrdersAction.OnCancellationChange(Cancellation(reason, text)))
        runCurrent()
    }

    private fun TestScope.confirm() {
        viewModel.onAction(OrdersAction.OnConfirmClick(checkNotNull(state.question).second))
        runCurrent()
    }

    private fun actionsTest(vararg orders: Order, hasActions: Boolean = true, body: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        server = FakeOrderServer(virtualClock).apply { save(*orders) }
        val changer = if (hasActions) OrderChanger(server, STORE) else null
        viewModel = OrdersViewModel(OrderFeed(server, STORE, virtualClock), SeenOrders(), FakeAlertSound(), virtualClock, changer)
        backgroundScope.launch { viewModel.state.collect {} }
        backgroundScope.launch { viewModel.failures.collect { failures += it } }
        runCurrent()
        try {
            body()
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
