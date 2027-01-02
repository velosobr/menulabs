package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.velosobr.menulabs.app.core.presentation.component.ActionBar
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.Notice
import io.github.velosobr.menulabs.app.core.presentation.component.NoticeStyle
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.action_mark_refunded_card
import io.github.velosobr.menulabs.app.resources.changed
import io.github.velosobr.menulabs.app.resources.changed_text
import io.github.velosobr.menulabs.app.resources.order_unknown
import io.github.velosobr.menulabs.app.resources.order_unknown_text
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OrderActionBar(order: Order, state: OrdersState, onAction: (OrdersAction) -> Unit) {
    val action = state.actionOf(order)
    val wayOut = state.wayOutOf(order)
    when {
        action != null -> ActionBar(secondary = wayOut?.let { { WayOutButton(order, it, state, onAction) } }) { OrderActionButton(order, action, state, onAction, it) }
        wayOut != null -> ActionBar { WayOutButton(order, wayOut, state, onAction, it) }
    }
}

@Composable
private fun WayOutButton(order: Order, action: OrderAction, state: OrdersState, onAction: (OrdersAction) -> Unit, modifier: Modifier = Modifier) {
    val sending = state.sendingOf(order)
    ActionButton(
        text = actionText(action, order),
        onClick = { onAction(OrdersAction.OnChangeClick(ChangeRequest(order.id, order.number, action))) },
        modifier = modifier,
        style = ActionStyle.DANGER_TEXT,
        isEnabled = state.isConnected && (sending == null || sending.needsReason),
        isLoading = sending?.needsReason == true,
    )
}

@Composable
internal fun OrderActionButton(
    order: Order,
    action: OrderAction,
    state: OrdersState,
    onAction: (OrdersAction) -> Unit,
    modifier: Modifier = Modifier,
    style: ActionStyle = ActionStyle.PRIMARY,
    isOnCard: Boolean = false,
) {
    val sending = state.sendingOf(order)
    ActionButton(
        text = if (isOnCard && action == OrderAction.MARK_REFUNDED) stringResource(Res.string.action_mark_refunded_card) else actionText(action, order),
        onClick = { onAction(OrdersAction.OnChangeClick(ChangeRequest(order.id, order.number, action))) },
        modifier = modifier,
        style = style,
        isEnabled = state.isConnected && sending?.needsReason != true,
        isLoading = sending?.needsReason == false,
    )
}

@Composable
internal fun ChangedElsewhereNotice(order: Order) {
    Notice(
        title = order.events.lastOrNull()?.let { changeText(it) } ?: stringResource(Res.string.changed),
        text = stringResource(Res.string.changed_text),
        style = NoticeStyle.INFO,
    )
}

@Composable
internal fun NewerAppNotice() {
    Notice(
        title = stringResource(Res.string.order_unknown),
        text = stringResource(Res.string.order_unknown_text),
        style = NoticeStyle.WARNING,
    )
}
