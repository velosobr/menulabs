package io.github.velosobr.menulabs.app.orders

import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime

const val STORE = "brasa-27"
val openingTime = Instant.parse("2026-12-30T22:00:00Z")

val pendingCash = Payment(PaymentMethod.CASH, PaymentStatus.PENDING, listOf(PaymentStatus.CONFIRMED), changeFor = null, isRefundDue = false)
val pendingPix = pendingCash.copy(method = PaymentMethod.PIX)
val paidPix = pendingPix.copy(status = PaymentStatus.CONFIRMED, nextStatuses = emptyList())
val dueRefund = paidPix.copy(nextStatuses = listOf(PaymentStatus.PENDING, PaymentStatus.REFUNDED), isRefundDue = true)

fun orderOf(
    number: Int,
    version: Long = 1,
    status: OrderStatus = OrderStatus.RECEIVED,
    isOpen: Boolean = true,
    payment: Payment = pendingCash,
) = Order(
    id = "order-$number",
    version = version,
    number = number,
    source = OrderSource.STOREFRONT,
    status = status,
    nextStatuses = if (isOpen) nextStatusesOf(status, Fulfillment.PICKUP) else emptyList(),
    cancellation = null,
    placedAt = openingTime,
    customer = Customer("Cliente Exemplo", "+5511900000001"),
    fulfillment = Fulfillment.PICKUP,
    address = null,
    items = listOf(itemOf("X-salada", quantity = 2, total = 4400)),
    currency = "BRL",
    subtotal = 4400,
    deliveryFee = 0,
    total = 4400,
    payment = payment,
    trackingUrl = "https://menulabs.example/brasa-27/orders/code-$number",
    events = listOf(OrderEvent(openingTime, actor = null, OrderStatus.RECEIVED, paymentStatus = null)),
)

fun nextStatusesOf(status: OrderStatus, fulfillment: Fulfillment): List<OrderStatus> = when (status) {
    OrderStatus.RECEIVED -> listOf(OrderStatus.ACCEPTED, OrderStatus.REJECTED)
    OrderStatus.ACCEPTED -> listOf(OrderStatus.PREPARING, OrderStatus.CANCELLED)
    OrderStatus.PREPARING -> listOf(OrderStatus.READY, OrderStatus.CANCELLED)
    OrderStatus.READY -> listOf(if (fulfillment == Fulfillment.PICKUP) OrderStatus.COMPLETED else OrderStatus.OUT_FOR_DELIVERY, OrderStatus.CANCELLED)
    OrderStatus.OUT_FOR_DELIVERY -> listOf(OrderStatus.COMPLETED, OrderStatus.CANCELLED)
    OrderStatus.COMPLETED, OrderStatus.REJECTED, OrderStatus.CANCELLED -> emptyList()
    OrderStatus.UNKNOWN -> listOf(OrderStatus.UNKNOWN)
}

/** What the server answers when the change works. */
fun Order.after(action: OrderAction, actor: String = "Beatriz"): Order = when (action) {
    OrderAction.ACCEPT -> movedTo(OrderStatus.ACCEPTED, actor)
    OrderAction.PREPARE -> movedTo(OrderStatus.PREPARING, actor)
    OrderAction.MARK_READY -> movedTo(OrderStatus.READY, actor)
    OrderAction.SEND_OUT -> movedTo(OrderStatus.OUT_FOR_DELIVERY, actor)
    OrderAction.COMPLETE -> movedTo(OrderStatus.COMPLETED, actor)
    OrderAction.REJECT -> movedTo(OrderStatus.REJECTED, actor)
    OrderAction.CANCEL -> movedTo(OrderStatus.CANCELLED, actor).let { it.copy(payment = if (it.payment.status == PaymentStatus.CONFIRMED) dueRefund else it.payment) }
    OrderAction.RECEIVE_AND_COMPLETE -> withPayment(PaymentStatus.CONFIRMED, actor).movedTo(OrderStatus.COMPLETED, actor)
    OrderAction.CONFIRM_PIX -> withPayment(PaymentStatus.CONFIRMED, actor)
    OrderAction.MARK_REFUNDED -> withPayment(PaymentStatus.REFUNDED, actor)
}

fun Order.movedTo(status: OrderStatus, actor: String) = copy(
    version = version + 1,
    status = status,
    nextStatuses = nextStatusesOf(status, fulfillment),
    events = events + OrderEvent(openingTime, actor, status, paymentStatus = null),
)

private fun Order.withPayment(status: PaymentStatus, actor: String) = copy(
    version = version + 1,
    payment = payment.copy(status = status, nextStatuses = emptyList(), isRefundDue = false),
    events = events + OrderEvent(openingTime, actor, orderStatus = null, status),
)

fun Order.request(action: OrderAction) = ChangeRequest(id, number, action)

fun itemOf(name: String, quantity: Int = 1, total: Long = 1000) =
    OrderItem(quantity, name, variantName = null, options = emptyList(), note = null, total = total)

@OptIn(ExperimentalCoroutinesApi::class)
val TestScope.virtualClock: Clock
    get() = object : Clock {
        override fun now(): Instant = openingTime + currentTime.milliseconds
    }
