package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.CancellationReason
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import io.github.velosobr.menulabs.shared.isRefundDue
import io.github.velosobr.menulabs.shared.nextStatuses
import java.time.Instant
import java.util.UUID

data class OrderResponse(
    val id: UUID,
    val trackingCode: String,
    val version: Int,
    val number: Int,
    val source: OrderSource,
    val status: OrderStatus,
    val nextStatuses: Set<OrderStatus>,
    val fulfillment: Fulfillment,
    val placedAt: Instant,
    val customer: CustomerResponse,
    val address: AddressResponse?,
    val items: List<OrderItemResponse>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: PaymentResponse,
    val cancellation: CancellationResponse?,
    val events: List<OrderEventResponse>,
)

data class CustomerResponse(val name: String, val phone: String?)

data class AddressResponse(
    val street: String,
    val number: String,
    val complement: String?,
    val neighborhood: String?,
    val reference: String?,
)

data class OrderItemResponse(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Long,
    val total: Long,
    val note: String?,
    val groups: List<OrderItemGroupResponse>,
)

data class OrderItemGroupResponse(val name: String, val includedQuantity: Int, val charge: Long, val options: List<OrderItemOptionResponse>)

data class OrderItemOptionResponse(val name: String, val quantity: Int, val price: Long)

data class PaymentResponse(
    val method: PaymentMethod,
    val status: PaymentStatus,
    val nextStatuses: Set<PaymentStatus>,
    val changeFor: Long?,
    val refundDue: Boolean,
)

data class CancellationResponse(val reason: CancellationReason, val text: String?)

/** Sets either the status of the order or the one of the payment. */
data class OrderEventResponse(
    val at: Instant,
    val actor: OrderActor,
    val actorName: String?,
    val previousOrderStatus: OrderStatus?,
    val orderStatus: OrderStatus?,
    val previousPaymentStatus: PaymentStatus?,
    val paymentStatus: PaymentStatus?,
    val reason: CancellationReason?,
)

internal fun Order.toResponse() = OrderResponse(
    id = id,
    trackingCode = trackingCode,
    version = version,
    number = number,
    source = source,
    status = status,
    nextStatuses = status.nextStatuses(fulfillment),
    fulfillment = fulfillment,
    placedAt = placedAt,
    customer = CustomerResponse(customer.name, customer.phone),
    address = address?.run { AddressResponse(street, number, complement, neighborhood, reference) },
    items = items.map { it.toResponse() },
    currency = currency,
    subtotal = subtotal.minorUnits,
    deliveryFee = deliveryFee.minorUnits,
    total = total.minorUnits,
    payment = PaymentResponse(
        method = payment.method,
        status = payment.status,
        nextStatuses = payment.status.nextStatuses(status),
        changeFor = payment.changeFor?.minorUnits,
        refundDue = isRefundDue(payment.status, status),
    ),
    cancellation = cancellation?.run { CancellationResponse(reason, text) },
    events = events.map { it.toResponse() },
)

/** Without what the store wrote and who works there. */
internal fun OrderResponse.forCustomer() = copy(
    cancellation = cancellation?.copy(text = null),
    events = events.map { it.copy(actorName = null) },
)

private fun OrderEvent.toResponse(): OrderEventResponse {
    val status = step as? OrderStep.StatusStep
    val payment = step as? OrderStep.PaymentStep
    return OrderEventResponse(
        at = at,
        actor = author.actor,
        actorName = author.name,
        previousOrderStatus = status?.from,
        orderStatus = status?.to,
        previousPaymentStatus = payment?.from,
        paymentStatus = payment?.to,
        reason = status?.cancellation?.reason,
    )
}

internal fun OrderItem.toResponse() = OrderItemResponse(
    productName = productName,
    variantName = variantName,
    quantity = quantity,
    unitPrice = unitPrice.minorUnits,
    total = total.minorUnits,
    note = note,
    groups = groups.map { group ->
        val options = group.options.map { OrderItemOptionResponse(it.name, it.quantity, it.price.minorUnits) }
        OrderItemGroupResponse(group.name, group.includedQuantity, group.charge.minorUnits, options)
    },
)

data class OrderQueueResponse(val orders: List<OrderResponse>, val cursor: String)

data class OrderChangesResponse(val changes: List<OrderChangeResponse>, val hasMore: Boolean)

data class OrderChangeResponse(val cursor: String, val order: OrderResponse)

internal fun OrderQueue.toResponse() = OrderQueueResponse(orders.map { it.toResponse() }, cursor.toString())

internal fun OrderChangePage.toResponse() = OrderChangesResponse(changes.map { it.toResponse() }, hasMore)

internal fun OrderChange.toResponse() = OrderChangeResponse(cursor.toString(), order.toResponse())
