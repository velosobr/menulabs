package io.github.velosobr.menulabs.app.orders.domain

import kotlin.time.Instant

data class Order(
    val id: String,
    val version: Long,
    val number: Int,
    val status: OrderStatus,
    val isOpen: Boolean,
    val placedAt: Instant,
    val customerName: String?,
    val fulfillment: Fulfillment,
    val neighborhood: String?,
    val items: List<OrderItem>,
    val currency: String,
    val total: Long,
    val payment: Payment,
)

data class OrderItem(val quantity: Int, val productName: String)

enum class OrderStatus {
    RECEIVED,
    ACCEPTED,
    PREPARING,
    READY,
    OUT_FOR_DELIVERY,
    COMPLETED,
    REJECTED,
    CANCELLED,
    UNKNOWN,
}

/** @param isRefundDue The order was paid and then undone, and the store has not returned the money yet. */
data class Payment(val method: PaymentMethod, val status: PaymentStatus, val changeFor: Long?, val isRefundDue: Boolean)

enum class PaymentMethod { PIX, CASH, CARD, UNKNOWN }

enum class PaymentStatus { PENDING, CONFIRMED, REFUNDED, UNKNOWN }

enum class Fulfillment { DELIVERY, PICKUP, UNKNOWN }

data class OrderQueue(val orders: List<Order>, val cursor: String)

data class OrderChange(val order: Order, val cursor: String)
