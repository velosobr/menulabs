package io.github.velosobr.menulabs.app.orders.data.mapper

import io.github.velosobr.menulabs.app.core.data.toEnumOr
import io.github.velosobr.menulabs.app.orders.data.dto.OrderChangeDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderPaymentDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderQueueDto
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderChange
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus

internal fun OrderQueueDto.toDomain() = OrderQueue(orders.map { it.toDomain() }, cursor)

internal fun OrderChangeDto.toDomain() = OrderChange(order.toDomain(), cursor)

internal fun OrderDto.toDomain() = Order(
    id = id,
    version = version,
    number = number,
    status = status.toEnumOr(OrderStatus.UNKNOWN),
    isOpen = nextStatuses.isNotEmpty() || payment.refundDue,
    placedAt = placedAt,
    customerName = customer?.name,
    fulfillment = fulfillment.toEnumOr(Fulfillment.UNKNOWN),
    neighborhood = address?.neighborhood,
    items = items.map { OrderItem(it.quantity, it.productName) },
    currency = currency,
    total = total,
    payment = payment.toDomain(),
)

private fun OrderPaymentDto.toDomain() = Payment(
    method = method.toEnumOr(PaymentMethod.UNKNOWN),
    status = status.toEnumOr(PaymentStatus.UNKNOWN),
    changeFor = changeFor,
    isRefundDue = refundDue,
)
