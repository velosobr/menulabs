package io.github.velosobr.menulabs.shared

public enum class PaymentTiming { UPFRONT, ON_HANDOVER }

public enum class PaymentMethod(public val timing: PaymentTiming) {
    PIX(PaymentTiming.UPFRONT),
    CASH(PaymentTiming.ON_HANDOVER),
    CARD(PaymentTiming.ON_HANDOVER),
}

public enum class PaymentStatus { PENDING, CONFIRMED, REFUNDED }

public fun PaymentStatus.nextStatuses(orderStatus: OrderStatus): Set<PaymentStatus> = when (this) {
    PaymentStatus.PENDING -> setOf(PaymentStatus.CONFIRMED)
    PaymentStatus.CONFIRMED -> when (orderStatus) {
        OrderStatus.RECEIVED, OrderStatus.ACCEPTED -> setOf(PaymentStatus.PENDING)
        OrderStatus.REJECTED, OrderStatus.CANCELLED -> setOf(PaymentStatus.PENDING, PaymentStatus.REFUNDED)
        OrderStatus.COMPLETED -> setOf(PaymentStatus.REFUNDED)
        OrderStatus.PREPARING, OrderStatus.READY, OrderStatus.OUT_FOR_DELIVERY -> emptySet()
    }
    PaymentStatus.REFUNDED -> emptySet()
}

public fun isRefundDue(paymentStatus: PaymentStatus, orderStatus: OrderStatus): Boolean =
    paymentStatus == PaymentStatus.CONFIRMED && (orderStatus == OrderStatus.REJECTED || orderStatus == OrderStatus.CANCELLED)
