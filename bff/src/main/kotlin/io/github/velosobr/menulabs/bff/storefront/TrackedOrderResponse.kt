package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.backend.BackendOrder
import io.github.velosobr.menulabs.bff.order.OrderItemResponse
import io.github.velosobr.menulabs.bff.order.toResponse
import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.StoreAddress
import java.time.Instant

private const val PICKUP = "PICKUP"

data class TrackedOrderResponse(
    val trackingCode: String,
    val trackingUrl: String,
    val number: Int,
    val status: String,
    val cancellationReason: String?,
    val fulfillment: String,
    val pickupAddress: StoreAddress?,
    val placedAt: Instant,
    val items: List<OrderItemResponse>,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: TrackedPaymentResponse,
    val store: PublicStore,
)

data class TrackedPaymentResponse(val method: String, val status: String, val changeFor: Long?, val pixCopyPaste: String?)

/** The customer may forward the link, so neither the notes nor what the store wrote are in the answer. */
internal fun BackendOrder.toTrackedOrder(store: Store) = TrackedOrderResponse(
    trackingCode = trackingCode,
    trackingUrl = store.trackingUrlOf(trackingCode),
    number = number,
    status = status,
    cancellationReason = cancellation?.reason,
    fulfillment = fulfillment,
    pickupAddress = store.address.takeIf { fulfillment == PICKUP },
    placedAt = placedAt,
    items = items.map { it.toResponse().copy(note = null) },
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    payment = TrackedPaymentResponse(payment.method, payment.status, payment.changeFor, pixCopyPaste = null),
    store = store.profile,
)
