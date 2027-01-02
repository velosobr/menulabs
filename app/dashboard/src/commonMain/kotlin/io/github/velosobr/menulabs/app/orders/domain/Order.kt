package io.github.velosobr.menulabs.app.orders.domain

import kotlin.time.Instant

data class Order(
    val id: String,
    val version: Long,
    val number: Int,
    val source: OrderSource,
    val status: OrderStatus,
    val nextStatuses: List<OrderStatus>,
    val cancellation: Cancellation?,
    val placedAt: Instant,
    val customer: Customer?,
    val fulfillment: Fulfillment,
    val address: Address?,
    val items: List<OrderItem>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: Payment,
    val trackingUrl: String,
    val events: List<OrderEvent>,
) {
    val isOpen: Boolean get() = nextStatuses.isNotEmpty() || payment.isRefundDue
    val customerName: String? get() = customer?.name
    val neighborhood: String? get() = address?.neighborhood
}

/** As text, it hides the person. */
data class Customer(val name: String, val phone: String?) {
    override fun toString() = "Customer"
}

/** As text, it hides the place. */
data class Address(
    val street: String,
    val number: String,
    val complement: String?,
    val neighborhood: String?,
    val reference: String?,
) {
    override fun toString() = "Address"
}

/** As text, it hides what the customer wrote. */
data class OrderItem(
    val quantity: Int,
    val productName: String,
    val variantName: String?,
    val options: List<SelectedOption>,
    val note: String?,
    val total: Long,
) {
    override fun toString() = "$quantity $productName"
}

data class SelectedOption(val quantity: Int, val name: String)

enum class OrderSource { STOREFRONT, MANUAL, UNKNOWN }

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

/** As text, it hides what the store wrote. */
data class Cancellation(val reason: CancellationReason, val text: String?) {
    override fun toString() = "Cancellation($reason)"
}

enum class CancellationReason { CUSTOMER_REQUEST, ITEM_UNAVAILABLE, STORE_OVERLOADED, OUT_OF_DELIVERY_AREA, NOT_PAID, OTHER, UNKNOWN }

/** @param isRefundDue The order was paid and then undone, and the store has not returned the money yet. */
data class Payment(
    val method: PaymentMethod,
    val status: PaymentStatus,
    val nextStatuses: List<PaymentStatus>,
    val changeFor: Long?,
    val isRefundDue: Boolean,
) {
    val isPixPending: Boolean get() = method == PaymentMethod.PIX && status == PaymentStatus.PENDING
}

enum class PaymentMethod { PIX, CASH, CARD, UNKNOWN }

enum class PaymentStatus { PENDING, CONFIRMED, REFUNDED, UNKNOWN }

enum class Fulfillment { DELIVERY, PICKUP, UNKNOWN }

/**
 * As text, it hides who did it.
 *
 * @param actor A person of the store, or null for the customer.
 */
data class OrderEvent(val at: Instant, val actor: String?, val orderStatus: OrderStatus?, val paymentStatus: PaymentStatus?) {
    override fun toString() = "OrderEvent($at, $orderStatus, $paymentStatus)"
}

data class OrderQueue(val orders: List<Order>, val cursor: String)

data class OrderChange(val order: Order, val cursor: String)
