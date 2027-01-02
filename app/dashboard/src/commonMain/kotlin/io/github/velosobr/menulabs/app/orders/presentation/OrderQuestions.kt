package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.ChoiceSheet
import io.github.velosobr.menulabs.app.core.presentation.component.ConfirmDialog
import io.github.velosobr.menulabs.app.core.presentation.component.InputField
import io.github.velosobr.menulabs.app.core.presentation.component.Notice
import io.github.velosobr.menulabs.app.core.presentation.component.NoticeStyle
import io.github.velosobr.menulabs.app.core.presentation.component.RadioOption
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.reasonsTo
import io.github.velosobr.menulabs.app.orders.request
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.back
import io.github.velosobr.menulabs.app.resources.question_cancel
import io.github.velosobr.menulabs.app.resources.question_cancel_confirm
import io.github.velosobr.menulabs.app.resources.question_cancel_text
import io.github.velosobr.menulabs.app.resources.question_dismiss
import io.github.velosobr.menulabs.app.resources.question_pix
import io.github.velosobr.menulabs.app.resources.question_pix_confirm
import io.github.velosobr.menulabs.app.resources.question_pix_text
import io.github.velosobr.menulabs.app.resources.question_reason
import io.github.velosobr.menulabs.app.resources.question_reason_help
import io.github.velosobr.menulabs.app.resources.question_refund
import io.github.velosobr.menulabs.app.resources.question_refund_confirm
import io.github.velosobr.menulabs.app.resources.question_refund_text
import io.github.velosobr.menulabs.app.resources.question_reject
import io.github.velosobr.menulabs.app.resources.question_reject_confirm
import io.github.velosobr.menulabs.app.resources.question_reject_other_text
import io.github.velosobr.menulabs.app.resources.question_reject_text
import io.github.velosobr.menulabs.app.resources.refund_ahead
import io.github.velosobr.menulabs.app.resources.refund_ahead_other
import io.github.velosobr.menulabs.app.resources.refund_ahead_pix
import org.jetbrains.compose.resources.stringResource

private const val LONGEST_REASON = 200

@Composable
internal fun OrderQuestion(state: OrdersState, onAction: (OrdersAction) -> Unit) {
    val (order, request) = state.question ?: return
    val total = formatMoney(order.total, order.currency)
    val onConfirm = { onAction(OrdersAction.OnConfirmClick(request)) }
    val onDismiss = { onAction(OrdersAction.OnDismissQuestionClick) }
    when {
        request.action.needsReason -> ReasonSheet(order, request, state.isConnected, onAction, onConfirm, onDismiss)
        request.action == OrderAction.MARK_REFUNDED -> ConfirmDialog(
            title = stringResource(Res.string.question_refund, total),
            text = stringResource(Res.string.question_refund_text),
            confirmText = stringResource(Res.string.question_refund_confirm),
            dismissText = stringResource(Res.string.question_dismiss),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            isConfirmEnabled = state.isConnected,
        )
        else -> ConfirmDialog(
            title = stringResource(Res.string.question_pix, total),
            text = stringResource(Res.string.question_pix_text),
            confirmText = stringResource(Res.string.question_pix_confirm),
            dismissText = stringResource(Res.string.question_dismiss),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            isConfirmEnabled = state.isConnected,
        )
    }
}

@Composable
private fun ReasonSheet(
    order: Order,
    request: ChangeRequest,
    isConnected: Boolean,
    onAction: (OrdersAction) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isRejection = request.action == OrderAction.REJECT
    val number = order.number.toString()
    val chosen = request.cancellation
    val isOther = chosen?.reason == CancellationReason.OTHER
    val text = when {
        !isRejection -> Res.string.question_cancel_text
        isOther -> Res.string.question_reject_other_text
        else -> Res.string.question_reject_text
    }
    ChoiceSheet(stringResource(if (isRejection) Res.string.question_reject else Res.string.question_cancel, number), stringResource(text), onDismiss) {
        if (order.payment.status == PaymentStatus.CONFIRMED) RefundNotice(order)
        Column(Modifier.selectableGroup(), Arrangement.spacedBy(DesignTokens.space2)) {
            for (reason in order.reasonsTo(request.action)) {
                reason.label?.let { label ->
                    RadioOption(
                        text = stringResource(label),
                        isSelected = reason == chosen?.reason,
                        onSelect = { onAction(OrdersAction.OnCancellationChange(Cancellation(reason, text = null))) },
                    )
                }
            }
        }
        if (isOther) {
            InputField(
                value = chosen.text.orEmpty(),
                onValueChange = { onAction(OrdersAction.OnCancellationChange(chosen.copy(text = it))) },
                label = stringResource(Res.string.question_reason),
                help = stringResource(Res.string.question_reason_help),
                minLines = 2,
                maxLength = LONGEST_REASON,
            )
        }
        ActionButton(
            text = stringResource(if (isRejection) Res.string.question_reject_confirm else Res.string.question_cancel_confirm),
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            style = ActionStyle.DANGER,
            isEnabled = isConnected && request.isComplete,
        )
        ActionButton(stringResource(Res.string.back), onDismiss, Modifier.fillMaxWidth(), style = ActionStyle.TEXT)
    }
}

@Composable
private fun RefundNotice(order: Order) {
    Notice(
        title = stringResource(Res.string.refund_ahead, formatMoney(order.total, order.currency)),
        text = stringResource(if (order.payment.method == PaymentMethod.PIX) Res.string.refund_ahead_pix else Res.string.refund_ahead_other),
        style = NoticeStyle.WARNING,
    )
}
