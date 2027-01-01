package io.github.velosobr.menulabs.app.orders.presentation

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.ALL
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.IN_PROGRESS
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.NEW
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.READY
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.REFUND_DUE
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.pendingCash
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.error_store_blocked
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class OrdersStateTest {

    private val refund = pendingCash.copy(isRefundDue = true)

    private val everyKind = OrderStatus.entries.filter { it.ordinal <= OrderStatus.OUT_FOR_DELIVERY.ordinal }.map { orderOf(it.ordinal, status = it) } +
        orderOf(20, status = OrderStatus.REJECTED, payment = refund) +
        orderOf(21, status = OrderStatus.CANCELLED, payment = refund) +
        orderOf(22, status = OrderStatus.UNKNOWN)

    @Test
    fun `each filter shows its orders, and every order is in all`() {
        val shown = OrderFilter.entries.associateWith { stateOf(everyKind, it).shownOrders.map(Order::status) }

        assertEquals(everyKind.map { it.status }, shown[ALL])
        assertEquals(listOf(OrderStatus.RECEIVED), shown[NEW])
        assertEquals(listOf(OrderStatus.ACCEPTED, OrderStatus.PREPARING), shown[IN_PROGRESS])
        assertEquals(listOf(OrderStatus.READY, OrderStatus.OUT_FOR_DELIVERY), shown[READY])
        assertEquals(listOf(OrderStatus.REJECTED, OrderStatus.CANCELLED), shown[REFUND_DUE])
    }

    @Test
    fun `counts the orders of each filter, and leaves out the empty ones`() {
        assertEquals(mapOf(ALL to 8, NEW to 1, IN_PROGRESS to 2, READY to 2, REFUND_DUE to 2), stateOf(everyKind).counts)
        assertEquals(mapOf(ALL to 1, NEW to 1), stateOf(listOf(orderOf(1))).counts)
    }

    @Test
    fun `goes back to all when the chosen filter becomes empty`() {
        val state = stateOf(listOf(orderOf(1, status = OrderStatus.ACCEPTED)), NEW)

        assertEquals(ALL, state.filter)
        assertEquals(listOf(1), state.shownOrders.map { it.number })
    }

    @Test
    fun `has no orders while the queue is not open`() {
        for (feed in listOf(OrderFeedState.Loading, OrderFeedState.Failed(ApiError.NETWORK))) {
            assertEquals(emptyList<Order>(), OrdersState(feed, openingTime).shownOrders)
        }
    }

    @Test
    fun `says that the store is blocked`() {
        assertEquals(Res.string.error_store_blocked, ApiError.STORE_BLOCKED.ordersMessage)
    }

    private fun stateOf(orders: List<Order>, filter: OrderFilter = ALL) =
        OrdersState(OrderFeedState.Following(orders, disconnectedSince = null), openingTime, filter)
}
