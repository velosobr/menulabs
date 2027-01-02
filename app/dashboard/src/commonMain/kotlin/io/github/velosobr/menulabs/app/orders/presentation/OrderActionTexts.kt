package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.action_accept
import io.github.velosobr.menulabs.app.resources.action_cancel
import io.github.velosobr.menulabs.app.resources.action_complete
import io.github.velosobr.menulabs.app.resources.action_confirm_pix
import io.github.velosobr.menulabs.app.resources.action_mark_ready
import io.github.velosobr.menulabs.app.resources.action_mark_refunded
import io.github.velosobr.menulabs.app.resources.action_prepare
import io.github.velosobr.menulabs.app.resources.action_receive_and_complete
import io.github.velosobr.menulabs.app.resources.action_reject
import io.github.velosobr.menulabs.app.resources.changed
import io.github.velosobr.menulabs.app.resources.changed_accepted
import io.github.velosobr.menulabs.app.resources.changed_cancelled
import io.github.velosobr.menulabs.app.resources.changed_completed
import io.github.velosobr.menulabs.app.resources.changed_order
import io.github.velosobr.menulabs.app.resources.changed_out_for_delivery
import io.github.velosobr.menulabs.app.resources.changed_payment_confirmed
import io.github.velosobr.menulabs.app.resources.changed_payment_pending
import io.github.velosobr.menulabs.app.resources.changed_preparing
import io.github.velosobr.menulabs.app.resources.changed_ready
import io.github.velosobr.menulabs.app.resources.changed_refunded
import io.github.velosobr.menulabs.app.resources.changed_rejected
import io.github.velosobr.menulabs.app.resources.not_done_accept
import io.github.velosobr.menulabs.app.resources.not_done_cancel
import io.github.velosobr.menulabs.app.resources.not_done_complete
import io.github.velosobr.menulabs.app.resources.not_done_confirm_pix
import io.github.velosobr.menulabs.app.resources.not_done_mark_ready
import io.github.velosobr.menulabs.app.resources.not_done_mark_refunded
import io.github.velosobr.menulabs.app.resources.not_done_prepare
import io.github.velosobr.menulabs.app.resources.not_done_reject
import io.github.velosobr.menulabs.app.resources.not_done_send_out
import io.github.velosobr.menulabs.app.resources.not_done_unanswered
import io.github.velosobr.menulabs.app.resources.order_out_for_delivery
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun actionText(action: OrderAction, order: Order): String {
    val total = formatMoney(order.total, order.currency)
    return when (action) {
        OrderAction.ACCEPT -> stringResource(Res.string.action_accept)
        OrderAction.CONFIRM_PIX -> stringResource(Res.string.action_confirm_pix)
        OrderAction.PREPARE -> stringResource(Res.string.action_prepare)
        OrderAction.MARK_READY -> stringResource(Res.string.action_mark_ready)
        OrderAction.SEND_OUT -> stringResource(Res.string.order_out_for_delivery)
        OrderAction.RECEIVE_AND_COMPLETE -> stringResource(Res.string.action_receive_and_complete, total)
        OrderAction.COMPLETE -> stringResource(Res.string.action_complete)
        OrderAction.MARK_REFUNDED -> stringResource(Res.string.action_mark_refunded, total)
        OrderAction.REJECT -> stringResource(Res.string.action_reject)
        OrderAction.CANCEL -> stringResource(Res.string.action_cancel)
    }
}

private val OrderAction.notDone: StringResource
    get() = when (this) {
        OrderAction.ACCEPT -> Res.string.not_done_accept
        OrderAction.CONFIRM_PIX -> Res.string.not_done_confirm_pix
        OrderAction.PREPARE -> Res.string.not_done_prepare
        OrderAction.MARK_READY -> Res.string.not_done_mark_ready
        OrderAction.SEND_OUT -> Res.string.not_done_send_out
        OrderAction.RECEIVE_AND_COMPLETE, OrderAction.COMPLETE -> Res.string.not_done_complete
        OrderAction.MARK_REFUNDED -> Res.string.not_done_mark_refunded
        OrderAction.REJECT -> Res.string.not_done_reject
        OrderAction.CANCEL -> Res.string.not_done_cancel
    }

internal suspend fun failureText(failure: OrderFailure): String {
    val number = failure.request.number.toString()
    return when (failure.kind) {
        OrderFailure.Kind.NOT_DONE -> getString(failure.request.action.notDone, number)
        OrderFailure.Kind.UNANSWERED -> getString(Res.string.not_done_unanswered, number)
        OrderFailure.Kind.REFUSED -> getString((failure.error ?: ApiError.UNKNOWN).message)
        OrderFailure.Kind.CHANGED_ELSEWHERE -> {
            val (text, actor) = failure.event?.let { event -> event.change?.to(event.actor) } ?: (null to null)
            val change = if (text == null || actor == null) getString(Res.string.changed) else getString(text, actor)
            getString(Res.string.changed_order, number, change)
        }
    }
}

/** Null when the app does not know who changed the order, or how. */
@Composable
internal fun changeText(event: OrderEvent): String? = event.change?.let { change -> event.actor?.let { stringResource(change, it) } }

private val OrderEvent.change: StringResource?
    get() = when (orderStatus) {
        OrderStatus.ACCEPTED -> Res.string.changed_accepted
        OrderStatus.PREPARING -> Res.string.changed_preparing
        OrderStatus.READY -> Res.string.changed_ready
        OrderStatus.OUT_FOR_DELIVERY -> Res.string.changed_out_for_delivery
        OrderStatus.COMPLETED -> Res.string.changed_completed
        OrderStatus.REJECTED -> Res.string.changed_rejected
        OrderStatus.CANCELLED -> Res.string.changed_cancelled
        OrderStatus.RECEIVED, OrderStatus.UNKNOWN -> null
        null -> when (paymentStatus) {
            PaymentStatus.PENDING -> Res.string.changed_payment_pending
            PaymentStatus.CONFIRMED -> Res.string.changed_payment_confirmed
            PaymentStatus.REFUNDED -> Res.string.changed_refunded
            PaymentStatus.UNKNOWN, null -> null
        }
    }
