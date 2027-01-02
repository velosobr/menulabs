package io.github.velosobr.menulabs.app.orders

import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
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

val pendingCash = Payment(PaymentMethod.CASH, PaymentStatus.PENDING, changeFor = null, isRefundDue = false)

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
    isOpen = isOpen,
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

fun itemOf(name: String, quantity: Int = 1, total: Long = 1000) =
    OrderItem(quantity, name, variantName = null, options = emptyList(), note = null, total = total)

@OptIn(ExperimentalCoroutinesApi::class)
val TestScope.virtualClock: Clock
    get() = object : Clock {
        override fun now(): Instant = openingTime + currentTime.milliseconds
    }
