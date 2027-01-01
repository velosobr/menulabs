package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bike
import io.github.velosobr.menulabs.app.resources.elapsed_hours
import io.github.velosobr.menulabs.app.resources.elapsed_hours_and_minutes
import io.github.velosobr.menulabs.app.resources.elapsed_minutes
import io.github.velosobr.menulabs.app.resources.elapsed_now
import io.github.velosobr.menulabs.app.resources.order_accepted
import io.github.velosobr.menulabs.app.resources.order_cancelled
import io.github.velosobr.menulabs.app.resources.order_completed
import io.github.velosobr.menulabs.app.resources.order_delivery
import io.github.velosobr.menulabs.app.resources.order_delivery_to
import io.github.velosobr.menulabs.app.resources.order_out_for_delivery
import io.github.velosobr.menulabs.app.resources.order_pickup
import io.github.velosobr.menulabs.app.resources.order_preparing
import io.github.velosobr.menulabs.app.resources.order_ready
import io.github.velosobr.menulabs.app.resources.order_received
import io.github.velosobr.menulabs.app.resources.order_rejected
import io.github.velosobr.menulabs.app.resources.orders_failed_text
import io.github.velosobr.menulabs.app.resources.orders_filter_all
import io.github.velosobr.menulabs.app.resources.orders_filter_in_progress
import io.github.velosobr.menulabs.app.resources.orders_filter_new
import io.github.velosobr.menulabs.app.resources.orders_filter_ready
import io.github.velosobr.menulabs.app.resources.orders_filter_refund_due
import io.github.velosobr.menulabs.app.resources.payment_card_confirmed
import io.github.velosobr.menulabs.app.resources.payment_card_delivery
import io.github.velosobr.menulabs.app.resources.payment_card_pickup
import io.github.velosobr.menulabs.app.resources.payment_cash_change
import io.github.velosobr.menulabs.app.resources.payment_cash_confirmed
import io.github.velosobr.menulabs.app.resources.payment_cash_delivery
import io.github.velosobr.menulabs.app.resources.payment_cash_pickup
import io.github.velosobr.menulabs.app.resources.payment_pix_confirmed
import io.github.velosobr.menulabs.app.resources.payment_pix_pending
import io.github.velosobr.menulabs.app.resources.payment_refund_due
import io.github.velosobr.menulabs.app.resources.shopping_bag
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val OrderStatus.label: StringResource?
    get() = when (this) {
        OrderStatus.RECEIVED -> Res.string.order_received
        OrderStatus.ACCEPTED -> Res.string.order_accepted
        OrderStatus.PREPARING -> Res.string.order_preparing
        OrderStatus.READY -> Res.string.order_ready
        OrderStatus.OUT_FOR_DELIVERY -> Res.string.order_out_for_delivery
        OrderStatus.COMPLETED -> Res.string.order_completed
        OrderStatus.REJECTED -> Res.string.order_rejected
        OrderStatus.CANCELLED -> Res.string.order_cancelled
        OrderStatus.UNKNOWN -> null
    }

internal val OrderStatus.needsAction: Boolean
    get() = this == OrderStatus.RECEIVED || this == OrderStatus.REJECTED || this == OrderStatus.CANCELLED

internal val OrderFilter.label: StringResource
    get() = when (this) {
        OrderFilter.ALL -> Res.string.orders_filter_all
        OrderFilter.NEW -> Res.string.orders_filter_new
        OrderFilter.IN_PROGRESS -> Res.string.orders_filter_in_progress
        OrderFilter.READY -> Res.string.orders_filter_ready
        OrderFilter.REFUND_DUE -> Res.string.orders_filter_refund_due
    }

internal val Payment.needsAction: Boolean
    get() = isRefundDue || (method == PaymentMethod.PIX && status == PaymentStatus.PENDING)

internal val Fulfillment.icon: DrawableResource?
    get() = when (this) {
        Fulfillment.DELIVERY -> Res.drawable.bike
        Fulfillment.PICKUP -> Res.drawable.shopping_bag
        Fulfillment.UNKNOWN -> null
    }

internal val ApiError.ordersMessage: StringResource
    get() = when (this) {
        ApiError.APP_UPDATE_REQUIRED, ApiError.UNAUTHORIZED, ApiError.FORBIDDEN, ApiError.STORE_BLOCKED, ApiError.NOT_FOUND -> message
        else -> Res.string.orders_failed_text
    }

@Composable
internal fun fulfillmentText(order: Order): String? = when (order.fulfillment) {
    Fulfillment.DELIVERY -> order.neighborhood?.let { stringResource(Res.string.order_delivery_to, it) }
        ?: stringResource(Res.string.order_delivery)
    Fulfillment.PICKUP -> stringResource(Res.string.order_pickup)
    Fulfillment.UNKNOWN -> null
}

@Composable
internal fun paymentText(order: Order): String? {
    val payment = order.payment
    if (payment.isRefundDue) return stringResource(Res.string.payment_refund_due, formatMoney(order.total, order.currency))
    return when (payment.status) {
        PaymentStatus.PENDING -> pendingPaymentText(order)
        PaymentStatus.CONFIRMED -> when (payment.method) {
            PaymentMethod.PIX -> stringResource(Res.string.payment_pix_confirmed)
            PaymentMethod.CASH -> stringResource(Res.string.payment_cash_confirmed)
            PaymentMethod.CARD -> stringResource(Res.string.payment_card_confirmed)
            PaymentMethod.UNKNOWN -> null
        }
        PaymentStatus.REFUNDED, PaymentStatus.UNKNOWN -> null
    }
}

@Composable
private fun pendingPaymentText(order: Order): String? {
    val changeFor = order.payment.changeFor
    val isPickup = order.fulfillment == Fulfillment.PICKUP
    return when (order.payment.method) {
        PaymentMethod.PIX -> stringResource(Res.string.payment_pix_pending)
        PaymentMethod.CASH -> when {
            changeFor != null -> stringResource(Res.string.payment_cash_change, formatMoney(changeFor, order.currency))
            isPickup -> stringResource(Res.string.payment_cash_pickup)
            else -> stringResource(Res.string.payment_cash_delivery)
        }
        PaymentMethod.CARD -> stringResource(if (isPickup) Res.string.payment_card_pickup else Res.string.payment_card_delivery)
        PaymentMethod.UNKNOWN -> null
    }
}

@Composable
internal fun elapsedText(since: Instant, now: Instant): String {
    val elapsed = (now - since).inWholeMinutes.coerceAtLeast(0).toInt()
    val (hours, minutes) = elapsed / 60 to elapsed % 60
    return when {
        elapsed == 0 -> stringResource(Res.string.elapsed_now)
        hours == 0 -> stringResource(Res.string.elapsed_minutes, minutes)
        minutes == 0 -> stringResource(Res.string.elapsed_hours, hours)
        else -> stringResource(Res.string.elapsed_hours_and_minutes, hours, minutes)
    }
}
