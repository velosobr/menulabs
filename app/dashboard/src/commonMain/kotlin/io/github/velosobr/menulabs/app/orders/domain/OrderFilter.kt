package io.github.velosobr.menulabs.app.orders.domain

enum class OrderFilter {
    ALL,
    NEW,
    IN_PROGRESS,
    READY,
    REFUND_DUE;

    fun includes(order: Order): Boolean = when (this) {
        ALL -> true
        NEW -> order.status == OrderStatus.RECEIVED
        IN_PROGRESS -> order.status == OrderStatus.ACCEPTED || order.status == OrderStatus.PREPARING
        READY -> order.status == OrderStatus.READY || order.status == OrderStatus.OUT_FOR_DELIVERY
        REFUND_DUE -> order.payment.isRefundDue
    }
}
