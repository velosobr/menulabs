package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.message
import io.github.velosobr.menulabs.app.resources.message_accepted
import io.github.velosobr.menulabs.app.resources.message_accepted_pix_pending
import io.github.velosobr.menulabs.app.resources.message_cancelled
import io.github.velosobr.menulabs.app.resources.message_completed
import io.github.velosobr.menulabs.app.resources.message_other
import io.github.velosobr.menulabs.app.resources.message_out_for_delivery
import io.github.velosobr.menulabs.app.resources.message_preparing
import io.github.velosobr.menulabs.app.resources.message_ready
import io.github.velosobr.menulabs.app.resources.message_ready_pickup
import io.github.velosobr.menulabs.app.resources.message_reason_customer_request
import io.github.velosobr.menulabs.app.resources.message_reason_item_unavailable
import io.github.velosobr.menulabs.app.resources.message_reason_not_paid
import io.github.velosobr.menulabs.app.resources.message_reason_out_of_delivery_area
import io.github.velosobr.menulabs.app.resources.message_reason_store_overloaded
import io.github.velosobr.menulabs.app.resources.message_received
import io.github.velosobr.menulabs.app.resources.message_refund
import io.github.velosobr.menulabs.app.resources.message_rejected
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** What the store tells the customer now. It has no personal data. */
@Composable
internal fun customerMessage(order: Order): String =
    stringResource(Res.string.message, situationText(order), order.trackingUrl)

@Composable
private fun situationText(order: Order): String {
    val number = order.number.toString()
    val isPickup = order.fulfillment == Fulfillment.PICKUP
    return when (order.status) {
        OrderStatus.RECEIVED -> stringResource(Res.string.message_received, number)
        OrderStatus.ACCEPTED -> stringResource(if (order.payment.isPixPending) Res.string.message_accepted_pix_pending else Res.string.message_accepted, number)
        OrderStatus.PREPARING -> stringResource(Res.string.message_preparing, number)
        OrderStatus.READY -> stringResource(if (isPickup) Res.string.message_ready_pickup else Res.string.message_ready, number)
        OrderStatus.OUT_FOR_DELIVERY -> stringResource(Res.string.message_out_for_delivery, number)
        OrderStatus.COMPLETED -> stringResource(Res.string.message_completed, number)
        OrderStatus.REJECTED, OrderStatus.CANCELLED -> endingText(order, number)
        OrderStatus.UNKNOWN -> stringResource(Res.string.message_other, number)
    }
}

@Composable
private fun endingText(order: Order, number: String): String {
    val ending = stringResource(if (order.status == OrderStatus.REJECTED) Res.string.message_rejected else Res.string.message_cancelled, number)
    val reason = order.cancellation?.reason?.publicText?.let { stringResource(it) }
    val refund = if (order.payment.isRefundDue) stringResource(Res.string.message_refund, formatMoney(order.total, order.currency)) else null
    return listOfNotNull(ending, reason, refund).joinToString(" ")
}

/** What the store wrote about another reason stays in the store. */
private val CancellationReason.publicText: StringResource?
    get() = when (this) {
        CancellationReason.CUSTOMER_REQUEST -> Res.string.message_reason_customer_request
        CancellationReason.ITEM_UNAVAILABLE -> Res.string.message_reason_item_unavailable
        CancellationReason.STORE_OVERLOADED -> Res.string.message_reason_store_overloaded
        CancellationReason.OUT_OF_DELIVERY_AREA -> Res.string.message_reason_out_of_delivery_area
        CancellationReason.NOT_PAID -> Res.string.message_reason_not_paid
        CancellationReason.OTHER, CancellationReason.UNKNOWN -> null
    }
