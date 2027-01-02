package io.github.velosobr.menulabs.app.orders.domain

enum class OrderAction {
    ACCEPT,
    CONFIRM_PIX,
    PREPARE,
    MARK_READY,
    SEND_OUT,
    RECEIVE_AND_COMPLETE,
    COMPLETE,
    MARK_REFUNDED,
    REJECT,
    CANCEL;

    val needsReason: Boolean get() = this == REJECT || this == CANCEL
}

/** The one that moves the order forward now, or null when there is none that the app knows. */
val Order.nextAction: OrderAction?
    get() {
        if (payment.isRefundDue) return OrderAction.MARK_REFUNDED.takeIf { PaymentStatus.REFUNDED in payment.nextStatuses }
        val isPaid = payment.status == PaymentStatus.CONFIRMED
        return when {
            status == OrderStatus.UNKNOWN -> null
            OrderStatus.ACCEPTED in nextStatuses -> OrderAction.ACCEPT
            OrderStatus.PREPARING in nextStatuses -> when {
                isPaid || payment.method in paidOnHandover -> OrderAction.PREPARE
                else -> pixConfirmation
            }
            OrderStatus.READY in nextStatuses -> OrderAction.MARK_READY
            OrderStatus.OUT_FOR_DELIVERY in nextStatuses -> OrderAction.SEND_OUT
            OrderStatus.COMPLETED in nextStatuses -> when {
                isPaid -> OrderAction.COMPLETE
                payment.method in paidOnHandover -> OrderAction.RECEIVE_AND_COMPLETE
                else -> pixConfirmation
            }
            else -> null
        }
    }

/** The one that ends the order without serving it. */
val Order.wayOut: OrderAction?
    get() = when {
        status == OrderStatus.UNKNOWN -> null
        OrderStatus.REJECTED in nextStatuses -> OrderAction.REJECT
        OrderStatus.CANCELLED in nextStatuses -> OrderAction.CANCEL
        else -> null
    }

/** The order waits for something that only a newer version of the app knows. */
val Order.needsNewerApp: Boolean
    get() = isOpen && nextAction == null

/** The ones that make sense for this order, from the most common. */
fun Order.reasonsTo(action: OrderAction): List<CancellationReason> {
    val reasons = if (action == OrderAction.REJECT) rejectionReasons else cancellationReasons
    return reasons.filter { reason ->
        when (reason) {
            CancellationReason.OUT_OF_DELIVERY_AREA -> fulfillment == Fulfillment.DELIVERY
            CancellationReason.NOT_PAID -> payment.isPixPending
            else -> true
        }
    }
}

private val rejectionReasons = listOf(
    CancellationReason.ITEM_UNAVAILABLE,
    CancellationReason.STORE_OVERLOADED,
    CancellationReason.OUT_OF_DELIVERY_AREA,
    CancellationReason.NOT_PAID,
    CancellationReason.CUSTOMER_REQUEST,
    CancellationReason.OTHER,
)

private val cancellationReasons = listOf(
    CancellationReason.CUSTOMER_REQUEST,
    CancellationReason.ITEM_UNAVAILABLE,
    CancellationReason.STORE_OVERLOADED,
    CancellationReason.NOT_PAID,
    CancellationReason.OTHER,
)

private val paidOnHandover = setOf(PaymentMethod.CASH, PaymentMethod.CARD)

private val Order.pixConfirmation: OrderAction?
    get() = OrderAction.CONFIRM_PIX.takeIf { payment.isPixPending && PaymentStatus.CONFIRMED in payment.nextStatuses }

internal fun OrderAction.isDone(order: Order): Boolean = when (this) {
    OrderAction.ACCEPT -> order.status == OrderStatus.ACCEPTED
    OrderAction.CONFIRM_PIX -> order.payment.status == PaymentStatus.CONFIRMED
    OrderAction.PREPARE -> order.status == OrderStatus.PREPARING
    OrderAction.MARK_READY -> order.status == OrderStatus.READY
    OrderAction.SEND_OUT -> order.status == OrderStatus.OUT_FOR_DELIVERY
    OrderAction.RECEIVE_AND_COMPLETE, OrderAction.COMPLETE -> order.status == OrderStatus.COMPLETED
    OrderAction.MARK_REFUNDED -> order.payment.status == PaymentStatus.REFUNDED
    OrderAction.REJECT -> order.status == OrderStatus.REJECTED
    OrderAction.CANCEL -> order.status == OrderStatus.CANCELLED
}

data class ChangeRequest(val orderId: String, val number: Int, val action: OrderAction, val cancellation: Cancellation? = null) {

    /** Has the reason that the action needs. */
    val isComplete: Boolean
        get() = when {
            !action.needsReason -> true
            cancellation == null -> false
            cancellation.reason == CancellationReason.OTHER -> !cancellation.text.isNullOrBlank()
            else -> true
        }
}
