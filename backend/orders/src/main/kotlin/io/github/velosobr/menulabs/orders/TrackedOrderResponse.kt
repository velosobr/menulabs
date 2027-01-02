package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.CancellationReason
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import java.time.Instant
import java.util.UUID

/** Anyone with the link reads it, so nothing that the customer or the store typed is here. */
data class TrackedOrderResponse(
    val storeId: UUID,
    val trackingCode: String,
    val number: Int,
    val status: OrderStatus,
    val cancellationReason: CancellationReason?,
    val fulfillment: Fulfillment,
    val placedAt: Instant,
    val items: List<TrackedItemResponse>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: TrackedPaymentResponse,
)

data class TrackedItemResponse(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Long,
    val total: Long,
    val groups: List<OrderItemGroupResponse>,
)

data class TrackedPaymentResponse(val method: PaymentMethod, val status: PaymentStatus, val changeFor: Long?)

internal fun Order.toTrackedResponse(storeId: StoreId) = TrackedOrderResponse(
    storeId = storeId.value,
    trackingCode = trackingCode,
    number = number,
    status = status,
    cancellationReason = cancellation?.reason,
    fulfillment = fulfillment,
    placedAt = placedAt,
    items = items.map { item ->
        with(item.toResponse()) { TrackedItemResponse(productName, variantName, quantity, unitPrice, total, groups) }
    },
    currency = currency,
    subtotal = subtotal.minorUnits,
    deliveryFee = deliveryFee.minorUnits,
    total = total.minorUnits,
    payment = TrackedPaymentResponse(payment.method, payment.status, payment.changeFor?.minorUnits),
)
