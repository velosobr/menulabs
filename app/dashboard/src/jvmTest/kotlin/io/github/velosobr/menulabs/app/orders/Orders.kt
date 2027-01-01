package io.github.velosobr.menulabs.app.orders

import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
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
    status = status,
    isOpen = isOpen,
    placedAt = openingTime,
    customerName = "Cliente Exemplo",
    fulfillment = Fulfillment.PICKUP,
    neighborhood = null,
    items = listOf(OrderItem(2, "X-salada")),
    currency = "BRL",
    total = 4400,
    payment = payment,
)

@OptIn(ExperimentalCoroutinesApi::class)
val TestScope.virtualClock: Clock
    get() = object : Clock {
        override fun now(): Instant = openingTime + currentTime.milliseconds
    }
