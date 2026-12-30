package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import java.time.Instant
import java.util.UUID

data class OrderResponse(
    val id: UUID,
    val version: Int,
    val number: Int,
    val status: OrderStatus,
    val fulfillment: Fulfillment,
    val placedAt: Instant,
    val customer: CustomerResponse,
    val items: List<OrderItemResponse>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: PaymentResponse,
)

data class CustomerResponse(val name: String, val phone: String)

data class OrderItemResponse(val productName: String, val quantity: Int, val unitPrice: Long, val total: Long)

data class PaymentResponse(val method: PaymentMethod, val status: PaymentStatus, val changeFor: Long?)

internal fun Order.toResponse() = OrderResponse(
    id = id,
    version = version,
    number = number,
    status = status,
    fulfillment = fulfillment,
    placedAt = placedAt,
    customer = CustomerResponse(customer.name, customer.phone),
    items = items.map { OrderItemResponse(it.productName, it.quantity, it.unitPrice.minorUnits, it.total.minorUnits) },
    currency = currency,
    subtotal = subtotal.minorUnits,
    deliveryFee = deliveryFee.minorUnits,
    total = total.minorUnits,
    payment = PaymentResponse(payment.method, payment.status, payment.changeFor?.minorUnits),
)

data class OrderQueueResponse(val orders: List<OrderResponse>, val cursor: String)

data class OrderChangesResponse(val changes: List<OrderChangeResponse>, val hasMore: Boolean)

data class OrderChangeResponse(val cursor: String, val order: OrderResponse)

internal fun OrderQueue.toResponse() = OrderQueueResponse(orders.map { it.toResponse() }, cursor.toString())

internal fun OrderChangePage.toResponse() = OrderChangesResponse(changes.map { it.toResponse() }, hasMore)

internal fun OrderChange.toResponse() = OrderChangeResponse(cursor.toString(), order.toResponse())
