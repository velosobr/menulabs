package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.Section
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.TwoColumns
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.order_customer
import io.github.velosobr.menulabs.app.resources.order_items
import io.github.velosobr.menulabs.app.resources.order_payment
import io.github.velosobr.menulabs.app.resources.order_title
import io.github.velosobr.menulabs.app.resources.order_total
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/** @param notices Above the order. */
@Composable
internal fun OrderAlone(order: Order, now: Instant, onBackClick: () -> Unit, notices: @Composable () -> Unit) {
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = onBackClick)
    Column {
        TopBar(stringResource(Res.string.order_title, order.number.toString()), onBackClick = onBackClick)
        val areNoticesFixed = !isFontLarge()
        if (areNoticesFixed) notices()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (!areNoticesFixed) notices()
            val sides = WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
            OrderDetails(order, now, hasNumber = false, Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides)))
        }
    }
}

// TODO(app-order-detail): add the contact, the full address, the history and the actions.
@Composable
internal fun OrderDetails(order: Order, now: Instant, hasNumber: Boolean, modifier: Modifier = Modifier) {
    TwoColumns(
        modifier = modifier.padding(DesignTokens.space4),
        first = {
            Heading(order, now, hasNumber)
            Section(order.customerName ?: stringResource(Res.string.order_customer)) { FulfillmentLine(order) }
        },
        second = {
            Section(stringResource(Res.string.order_items)) {
                OrderItems(order)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Total(order)
            }
            PaymentSection(order)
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
        ElapsedTime(order, now)
    }
}

@Composable
private fun Total(order: Order) {
    val style = MaterialTheme.typography.titleMedium
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Text(stringResource(Res.string.order_total), style = style)
        Text(formatMoney(order.total, order.currency), style = style)
    }
}

@Composable
private fun PaymentSection(order: Order) {
    val text = paymentText(order) ?: return
    val isDone = order.payment.status == PaymentStatus.CONFIRMED && !order.payment.isRefundDue
    Section(stringResource(Res.string.order_payment), trailing = { Tag(text, style = if (isDone) TagStyle.POSITIVE else TagStyle.ATTENTION) })
}
