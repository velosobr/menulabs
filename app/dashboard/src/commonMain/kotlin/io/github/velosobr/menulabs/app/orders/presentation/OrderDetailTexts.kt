package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.core.domain.map
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter.READY
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.event_accepted
import io.github.velosobr.menulabs.app.resources.event_cancelled
import io.github.velosobr.menulabs.app.resources.event_completed
import io.github.velosobr.menulabs.app.resources.event_out_for_delivery
import io.github.velosobr.menulabs.app.resources.event_payment_confirmed
import io.github.velosobr.menulabs.app.resources.event_payment_pending
import io.github.velosobr.menulabs.app.resources.event_pix_confirmed
import io.github.velosobr.menulabs.app.resources.event_preparing
import io.github.velosobr.menulabs.app.resources.event_ready
import io.github.velosobr.menulabs.app.resources.event_received
import io.github.velosobr.menulabs.app.resources.event_received_manual
import io.github.velosobr.menulabs.app.resources.event_received_manual_by
import io.github.velosobr.menulabs.app.resources.event_refunded
import io.github.velosobr.menulabs.app.resources.event_rejected
import io.github.velosobr.menulabs.app.resources.event_with_reason
import io.github.velosobr.menulabs.app.resources.order_address
import io.github.velosobr.menulabs.app.resources.order_address_reference
import io.github.velosobr.menulabs.app.resources.order_delivery
import io.github.velosobr.menulabs.app.resources.order_item
import io.github.velosobr.menulabs.app.resources.order_payment
import io.github.velosobr.menulabs.app.resources.order_pickup
import io.github.velosobr.menulabs.app.resources.order_pickup_at_store
import io.github.velosobr.menulabs.app.resources.order_price_free
import io.github.velosobr.menulabs.app.resources.payment_card
import io.github.velosobr.menulabs.app.resources.payment_card_delivery_note
import io.github.velosobr.menulabs.app.resources.payment_card_pickup_note
import io.github.velosobr.menulabs.app.resources.payment_cash
import io.github.velosobr.menulabs.app.resources.payment_change_delivery_note
import io.github.velosobr.menulabs.app.resources.payment_change_pickup_note
import io.github.velosobr.menulabs.app.resources.payment_pix
import io.github.velosobr.menulabs.app.resources.payment_pix_accepted_note
import io.github.velosobr.menulabs.app.resources.payment_pix_note
import io.github.velosobr.menulabs.app.resources.payment_refund_note
import io.github.velosobr.menulabs.app.resources.reason_customer_request
import io.github.velosobr.menulabs.app.resources.reason_item_unavailable
import io.github.velosobr.menulabs.app.resources.reason_not_paid
import io.github.velosobr.menulabs.app.resources.reason_other
import io.github.velosobr.menulabs.app.resources.reason_out_of_delivery_area
import io.github.velosobr.menulabs.app.resources.reason_store_overloaded
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val LINE_BREAK = '\n'

internal val Fulfillment.label: StringResource?
    get() = when (this) {
        Fulfillment.DELIVERY -> Res.string.order_delivery
        Fulfillment.PICKUP -> Res.string.order_pickup
        Fulfillment.UNKNOWN -> null
    }

internal val Fulfillment.place: StringResource?
    get() = if (this == Fulfillment.PICKUP) Res.string.order_pickup_at_store else label

internal val PaymentMethod.label: StringResource
    get() = when (this) {
        PaymentMethod.PIX -> Res.string.payment_pix
        PaymentMethod.CASH -> Res.string.payment_cash
        PaymentMethod.CARD -> Res.string.payment_card
        PaymentMethod.UNKNOWN -> Res.string.order_payment
    }

internal val CancellationReason.label: StringResource?
    get() = when (this) {
        CancellationReason.CUSTOMER_REQUEST -> Res.string.reason_customer_request
        CancellationReason.ITEM_UNAVAILABLE -> Res.string.reason_item_unavailable
        CancellationReason.STORE_OVERLOADED -> Res.string.reason_store_overloaded
        CancellationReason.OUT_OF_DELIVERY_AREA -> Res.string.reason_out_of_delivery_area
        CancellationReason.NOT_PAID -> Res.string.reason_not_paid
        CancellationReason.OTHER -> Res.string.reason_other
        CancellationReason.UNKNOWN -> null
    }

@Composable
internal fun addressText(address: Address): String {
    val street = stringResource(Res.string.order_address, address.street, address.number)
    return listOfNotNull(
        listOfNotNull(street, address.complement.orNullIfBlank()).joinToString(", "),
        address.neighborhood.orNullIfBlank(),
        address.reference.orNullIfBlank()?.let { stringResource(Res.string.order_address_reference, it) },
    ).joinToString(LINE_BREAK.toString())
}

@Composable
internal fun choicesText(item: OrderItem): String {
    val options = item.options.map { if (it.quantity > 1) stringResource(Res.string.order_item, it.quantity, it.name) else it.name }
    return (listOfNotNull(item.variantName) + options).joinToString(", ")
}

@Composable
internal fun deliveryFeeText(order: Order): String =
    if (order.deliveryFee == 0L) stringResource(Res.string.order_price_free) else formatMoney(order.deliveryFee, order.currency)

@Composable
internal fun paymentNote(order: Order): String? {
    val payment = order.payment
    val total = formatMoney(order.total, order.currency)
    return when {
        payment.isRefundDue -> stringResource(Res.string.payment_refund_note, total)
        payment.status != PaymentStatus.PENDING -> null
        else -> pendingPaymentNote(order, total)
    }
}

@Composable
private fun pendingPaymentNote(order: Order, total: String): String? {
    val isPickup = order.fulfillment == Fulfillment.PICKUP
    return when (order.payment.method) {
        PaymentMethod.PIX ->
            stringResource(if (order.status == OrderStatus.ACCEPTED) Res.string.payment_pix_accepted_note else Res.string.payment_pix_note, total)
        PaymentMethod.CASH -> order.payment.changeFor?.takeIf { it > order.total }?.let { changeFor ->
            stringResource(
                if (isPickup) Res.string.payment_change_pickup_note else Res.string.payment_change_delivery_note,
                formatMoney(changeFor - order.total, order.currency),
                formatMoney(changeFor, order.currency),
            )
        }
        PaymentMethod.CARD -> stringResource(if (isPickup) Res.string.payment_card_pickup_note else Res.string.payment_card_delivery_note)
        PaymentMethod.UNKNOWN -> null
    }
}

/** Null when the app does not know what happened. */
@Composable
internal fun eventText(event: OrderEvent, order: Order): String? {
    val text = when {
        event.orderStatus == OrderStatus.RECEIVED -> receivedText(event.actor, order.source)
        event.orderStatus != null -> event.orderStatus.textOf(event.actor)
        event.paymentStatus != null -> event.paymentStatus.textOf(event.actor, order.payment.method)
        else -> null
    }
    val reason = order.cancellation?.takeIf { event.orderStatus == OrderStatus.REJECTED || event.orderStatus == OrderStatus.CANCELLED }
    return if (text == null || reason == null) text else reasonText(reason)?.let { stringResource(Res.string.event_with_reason, text, it) } ?: text
}

@Composable
private fun receivedText(actor: String?, source: OrderSource): String = when {
    source != OrderSource.MANUAL -> stringResource(Res.string.event_received)
    actor == null -> stringResource(Res.string.event_received_manual)
    else -> stringResource(Res.string.event_received_manual_by, actor)
}

@Composable
private fun OrderStatus.textOf(actor: String?): String? {
    if (actor == null) return label?.let { stringResource(it) }
    val text = when (this) {
        OrderStatus.ACCEPTED -> Res.string.event_accepted
        OrderStatus.PREPARING -> Res.string.event_preparing
        OrderStatus.READY -> Res.string.event_ready
        OrderStatus.OUT_FOR_DELIVERY -> Res.string.event_out_for_delivery
        OrderStatus.COMPLETED -> Res.string.event_completed
        OrderStatus.REJECTED -> Res.string.event_rejected
        OrderStatus.CANCELLED -> Res.string.event_cancelled
        OrderStatus.RECEIVED, OrderStatus.UNKNOWN -> return null
    }
    return stringResource(text, actor)
}

@Composable
private fun PaymentStatus.textOf(actor: String?, method: PaymentMethod): String? {
    val text = when (this) {
        PaymentStatus.PENDING -> Res.string.event_payment_pending
        PaymentStatus.CONFIRMED -> if (method == PaymentMethod.PIX) Res.string.event_pix_confirmed else Res.string.event_payment_confirmed
        PaymentStatus.REFUNDED -> Res.string.event_refunded
        PaymentStatus.UNKNOWN -> return null
    }
    return actor?.let { stringResource(text, it) }
}

@Composable
private fun reasonText(cancellation: Cancellation): String? {
    cancellation.text.orNullIfBlank()?.let { return it }
    val text = stringResource(cancellation.reason.label ?: return null)
    return if (cancellation.reason == CancellationReason.NOT_PAID) text else text.replaceFirstChar(Char::lowercase)
}

private fun String?.orNullIfBlank(): String? = this?.takeIf(String::isNotBlank)
