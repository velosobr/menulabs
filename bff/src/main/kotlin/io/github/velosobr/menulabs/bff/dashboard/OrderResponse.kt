package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendChange
import io.github.velosobr.menulabs.bff.backend.BackendChanges
import io.github.velosobr.menulabs.bff.backend.BackendOrder
import io.github.velosobr.menulabs.bff.backend.BackendPayment
import io.github.velosobr.menulabs.bff.backend.BackendQueue
import io.github.velosobr.menulabs.bff.backend.DeliveryAddress
import io.github.velosobr.menulabs.bff.backend.OrderCustomer
import io.github.velosobr.menulabs.bff.order.OrderItemResponse
import io.github.velosobr.menulabs.bff.order.toResponse
import io.github.velosobr.menulabs.bff.store.Store
import java.time.Instant

data class OrderResponse(
    val id: String,
    val version: Int,
    val number: Int,
    val source: String,
    val status: String,
    val nextStatuses: List<String>,
    val cancellation: Nothing?,
    val fulfillment: String,
    val placedAt: Instant,
    val customer: OrderCustomer,
    val address: DeliveryAddress?,
    val items: List<OrderItemResponse>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: BackendPayment,
    val trackingUrl: String,
    val events: List<OrderEventResponse>,
)

data class OrderEventResponse(val at: Instant, val actor: String?, val orderStatus: String?, val paymentStatus: String?)

data class OrderQueueResponse(val orders: List<OrderResponse>, val cursor: String)

data class OrderChangesResponse(val changes: List<OrderChangeResponse>, val hasMore: Boolean)

data class OrderChangeResponse(val cursor: String, val order: OrderResponse)

internal fun BackendQueue.toResponse(store: Store) = OrderQueueResponse(orders.map { it.toResponse(store) }, cursor)

internal fun BackendChanges.toResponse(store: Store) = OrderChangesResponse(changes.map { it.toResponse(store) }, hasMore)

internal fun BackendChange.toResponse(store: Store) = OrderChangeResponse(cursor, order.toResponse(store))

// TODO(be-order-lifecycle): fill the cancellation and the other events.
internal fun BackendOrder.toResponse(store: Store) = OrderResponse(
    id = id,
    version = version,
    number = number,
    source = source,
    status = status,
    nextStatuses = nextStatuses,
    cancellation = null,
    fulfillment = fulfillment,
    placedAt = placedAt,
    customer = customer,
    address = address,
    items = items.map { it.toResponse() },
    currency = currency,
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    payment = payment,
    trackingUrl = store.trackingUrlOf(trackingCode),
    events = listOf(OrderEventResponse(placedAt, actor = null, orderStatus = "RECEIVED", paymentStatus = null)),
)
