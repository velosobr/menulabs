package io.github.velosobr.menulabs.shared

import io.github.velosobr.menulabs.shared.DomainErrorCode.INVALID_ORDER_TRANSITION
import io.github.velosobr.menulabs.shared.DomainErrorCode.PAYMENT_NOT_CONFIRMED
import io.github.velosobr.menulabs.shared.DomainErrorCode.REASON_REQUIRED

public enum class OrderStatus { RECEIVED, ACCEPTED, PREPARING, READY, OUT_FOR_DELIVERY, COMPLETED, REJECTED, CANCELLED }

public enum class CancellationReason { CUSTOMER_REQUEST, ITEM_UNAVAILABLE, STORE_OVERLOADED, OUT_OF_DELIVERY_AREA, NOT_PAID, OTHER }

public data class OrderStatusChange(
    val from: OrderStatus,
    val to: OrderStatus,
    val fulfillment: Fulfillment,
    val paymentTiming: PaymentTiming,
    val paymentStatus: PaymentStatus,
    val reason: CancellationReason? = null,
    val reasonText: String? = null,
)

public enum class StatusChangeResult { CHANGED, UNCHANGED }

public fun OrderStatus.nextStatuses(fulfillment: Fulfillment): Set<OrderStatus> = when (this) {
    OrderStatus.RECEIVED -> setOf(OrderStatus.ACCEPTED, OrderStatus.REJECTED)
    OrderStatus.ACCEPTED -> setOf(OrderStatus.PREPARING, OrderStatus.CANCELLED)
    OrderStatus.PREPARING -> setOf(OrderStatus.READY, OrderStatus.CANCELLED)
    OrderStatus.READY -> when (fulfillment) {
        Fulfillment.DELIVERY -> setOf(OrderStatus.OUT_FOR_DELIVERY, OrderStatus.CANCELLED)
        Fulfillment.PICKUP -> setOf(OrderStatus.COMPLETED, OrderStatus.CANCELLED)
    }
    OrderStatus.OUT_FOR_DELIVERY -> setOf(OrderStatus.COMPLETED, OrderStatus.CANCELLED)
    OrderStatus.COMPLETED, OrderStatus.REJECTED, OrderStatus.CANCELLED -> emptySet()
}

public fun checkOrderStatusChange(change: OrderStatusChange): Validated<StatusChangeResult> {
    if (change.to == change.from) return Validated.Valid(StatusChangeResult.UNCHANGED)
    val error = when {
        change.to !in change.from.nextStatuses(change.fulfillment) -> DomainError(INVALID_ORDER_TRANSITION, "to")
        change.needsConfirmedPayment() && change.paymentStatus != PaymentStatus.CONFIRMED ->
            DomainError(PAYMENT_NOT_CONFIRMED, "paymentStatus")
        change.to == OrderStatus.REJECTED || change.to == OrderStatus.CANCELLED -> change.reasonError()
        else -> null
    }
    return if (error == null) Validated.Valid(StatusChangeResult.CHANGED) else Validated.Invalid(listOf(error))
}

private fun OrderStatusChange.needsConfirmedPayment(): Boolean =
    to == OrderStatus.COMPLETED || (to == OrderStatus.PREPARING && paymentTiming == PaymentTiming.UPFRONT)

private fun OrderStatusChange.reasonError(): DomainError? = when {
    reason == null -> DomainError(REASON_REQUIRED, "reason")
    reason == CancellationReason.OTHER && reasonText.isNullOrBlank() -> DomainError(REASON_REQUIRED, "reasonText")
    else -> null
}
