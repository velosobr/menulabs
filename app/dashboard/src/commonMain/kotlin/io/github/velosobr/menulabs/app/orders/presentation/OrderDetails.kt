package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.QuickNoticeHost
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.TwoColumns
import io.github.velosobr.menulabs.app.core.presentation.dateAndTimeText
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.needsNewerApp
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.order_title
import kotlin.time.Instant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** @param notices Above the order. */
@Composable
internal fun OrderAlone(
    order: Order,
    state: OrdersState,
    onAction: (OrdersAction) -> Unit,
    quickNotices: SnackbarHostState,
    onFailure: (StringResource) -> Unit,
    notices: @Composable () -> Unit,
) {
    val onBackClick = { onAction(OrdersAction.OnCloseOrderClick) }
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = onBackClick)
    Column {
        TopBar(stringResource(Res.string.order_title, order.number.toString()), onBackClick = onBackClick)
        val areNoticesFixed = !isFontLarge()
        if (areNoticesFixed) notices()
        val sides = if (state.actionOf(order) == null && state.wayOutOf(order) == null) WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal else WindowInsetsSides.Horizontal
        WithQuickNotices(quickNotices, Modifier.weight(1f)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!areNoticesFixed) notices()
                OrderDetails(order, state, hasNumber = false, onFailure, Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides)))
            }
        }
        OrderActionBar(order, state, onAction)
    }
}

@Composable
internal fun OrderBeside(
    order: Order,
    state: OrdersState,
    onAction: (OrdersAction) -> Unit,
    quickNotices: SnackbarHostState,
    onFailure: (StringResource) -> Unit,
) {
    Column {
        WithQuickNotices(quickNotices, Modifier.weight(1f)) {
            key(order.id) { OrderDetails(order, state, hasNumber = true, onFailure, Modifier.verticalScroll(rememberScrollState())) }
        }
        OrderActionBar(order, state) { action ->
            onAction(OrdersAction.OnOrderClick(order.id))
            onAction(action)
        }
    }
}

@Composable
internal fun WithQuickNotices(state: SnackbarHostState, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier) {
        content()
        QuickNoticeHost(state, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
internal fun OrderDetails(order: Order, state: OrdersState, hasNumber: Boolean, onFailure: (StringResource) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(DesignTokens.space4), Arrangement.spacedBy(14.dp)) {
        if (state.wasChangedElsewhere(order)) ChangedElsewhereNotice(order)
        if (state.needsNewerApp(order)) NewerAppNotice()
        OrderSections(order, state.now, hasNumber, onFailure)
    }
}

@Composable
private fun OrderSections(order: Order, now: Instant, hasNumber: Boolean, onFailure: (StringResource) -> Unit) {
    TwoColumns(
        first = {
            Heading(order, now, hasNumber)
            CustomerSection(order, onFailure)
        },
        second = {
            ItemsSection(order)
            PaymentSection(order)
            LogSection(order)
        },
    )
}

@Composable
private fun Heading(order: Order, now: Instant, hasNumber: Boolean) {
    FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2), itemVerticalAlignment = Alignment.CenterVertically) {
            if (hasNumber) Text(order.number.toString(), style = MaterialTheme.typography.headlineLarge)
            StatusTag(order.status)
        }
        Text(
            dateAndTimeText(order.placedAt, now),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
