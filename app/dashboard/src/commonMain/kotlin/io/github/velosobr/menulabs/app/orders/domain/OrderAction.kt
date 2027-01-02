package io.github.velosobr.menulabs.app.orders.domain

enum class OrderAction { ACCEPT, CONFIRM_PIX, PREPARE, MARK_READY, SEND_OUT, RECEIVE_AND_COMPLETE, MARK_REFUNDED }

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
                // TODO(app-order-detail): complete an order that was already paid.
                isPaid -> null
                payment.method in paidOnHandover -> OrderAction.RECEIVE_AND_COMPLETE
                else -> pixConfirmation
            }
            else -> null
        }
    }

private val paidOnHandover = setOf(PaymentMethod.CASH, PaymentMethod.CARD)

private val Order.pixConfirmation: OrderAction?
    get() = OrderAction.CONFIRM_PIX.takeIf { payment.isPixPending && PaymentStatus.CONFIRMED in payment.nextStatuses }

internal fun OrderAction.isDone(order: Order): Boolean = when (this) {
    OrderAction.ACCEPT -> order.status == OrderStatus.ACCEPTED
    OrderAction.CONFIRM_PIX -> order.payment.status == PaymentStatus.CONFIRMED
    OrderAction.PREPARE -> order.status == OrderStatus.PREPARING
    OrderAction.MARK_READY -> order.status == OrderStatus.READY
    OrderAction.SEND_OUT -> order.status == OrderStatus.OUT_FOR_DELIVERY
    OrderAction.RECEIVE_AND_COMPLETE -> order.status == OrderStatus.COMPLETED
    OrderAction.MARK_REFUNDED -> order.payment.status == PaymentStatus.REFUNDED
}

data class ChangeRequest(val orderId: String, val number: Int, val action: OrderAction)
