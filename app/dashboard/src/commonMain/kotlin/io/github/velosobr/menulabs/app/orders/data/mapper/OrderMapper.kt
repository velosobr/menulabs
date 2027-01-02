package io.github.velosobr.menulabs.app.orders.data.mapper

import io.github.velosobr.menulabs.app.core.data.toEnumOr
import io.github.velosobr.menulabs.app.orders.data.dto.AddressDto
import io.github.velosobr.menulabs.app.orders.data.dto.CancellationDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderChangeDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderEventDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderItemDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderPaymentDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderQueueDto
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderChange
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.SelectedOption

internal fun OrderQueueDto.toDomain() = OrderQueue(orders.map { it.toDomain() }, cursor)

internal fun OrderChangeDto.toDomain() = OrderChange(order.toDomain(), cursor)

internal fun OrderDto.toDomain() = Order(
    id = id,
    version = version,
    number = number,
    source = source.toEnumOr(OrderSource.UNKNOWN),
    status = status.toEnumOr(OrderStatus.UNKNOWN),
    nextStatuses = nextStatuses.map { it.toEnumOr(OrderStatus.UNKNOWN) },
    cancellation = cancellation?.toDomain(),
    placedAt = placedAt,
    customer = customer?.let { Customer(it.name, it.phone) },
    fulfillment = fulfillment.toEnumOr(Fulfillment.UNKNOWN),
    address = address?.toDomain(),
    items = items.map { it.toDomain() },
    currency = currency,
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    payment = payment.toDomain(),
    trackingUrl = trackingUrl,
    events = events.map { it.toDomain() },
)

private fun CancellationDto.toDomain() = Cancellation(reason.toEnumOr(CancellationReason.UNKNOWN), text)

private fun AddressDto.toDomain() = Address(street, number, complement, neighborhood, reference)

private fun OrderItemDto.toDomain() = OrderItem(
    quantity = quantity,
    productName = productName,
    variantName = variantName,
    options = groups.flatMap { group -> group.options.map { SelectedOption(it.quantity, it.name) } },
    note = note,
    total = total,
)

private fun OrderPaymentDto.toDomain() = Payment(
    method = method.toEnumOr(PaymentMethod.UNKNOWN),
    status = status.toEnumOr(PaymentStatus.UNKNOWN),
    nextStatuses = nextStatuses.map { it.toEnumOr(PaymentStatus.UNKNOWN) },
    changeFor = changeFor,
    isRefundDue = refundDue,
)

private fun OrderEventDto.toDomain() = OrderEvent(
    at = at,
    actor = actor,
    orderStatus = orderStatus?.toEnumOr(OrderStatus.UNKNOWN),
    paymentStatus = paymentStatus?.toEnumOr(PaymentStatus.UNKNOWN),
)
