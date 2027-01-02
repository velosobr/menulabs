package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ContentCard
import io.github.velosobr.menulabs.app.core.presentation.component.ListRow
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.circle_alert
import io.github.velosobr.menulabs.app.resources.order_item
import io.github.velosobr.menulabs.app.resources.wallet
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** @param action Below the order, apart from the touch that opens it. */
@Composable
internal fun OrderCard(
    order: Order,
    now: Instant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable (Modifier) -> Unit)? = null,
) {
    ContentCard(modifier, onClick, footer = action) {
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(order.number.toString(), style = MaterialTheme.typography.titleLarge)
                StatusTag(order.status)
            }
            ElapsedTime(order, now)
        }
        CustomerAndTotal(order)
        OrderItems(order)
        FulfillmentLine(order)
        PaymentLine(order)
    }
}

@Composable
private fun CustomerAndTotal(order: Order) {
    val total = formatMoney(order.total, order.currency)
    val style = MaterialTheme.typography.titleMedium
    if (isFontLarge()) {
        Column {
            Text(order.customerName.orEmpty(), style = style)
            Text(total, style = style)
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space3)) {
            Text(order.customerName.orEmpty(), Modifier.weight(1f), style = style)
            Text(total, style = style)
        }
    }
}

@Composable
internal fun OrderRow(order: Order, now: Instant, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListRow(order.number.toString(), order.customerName.orEmpty(), fulfillmentText(order), modifier, isSelected, onClick) {
        StatusTag(order.status)
        ElapsedTime(order, now)
    }
}

@Composable
internal fun OrderItems(order: Order) {
    Column {
        order.items.forEach { Text(stringResource(Res.string.order_item, it.quantity, it.productName)) }
    }
}

@Composable
internal fun StatusTag(status: OrderStatus) {
    val label = status.label ?: return
    Tag(stringResource(label), style = if (status.needsAction) TagStyle.ATTENTION else TagStyle.NEUTRAL)
}

@Composable
internal fun ElapsedTime(order: Order, now: Instant) {
    Text(
        elapsedText(since = order.placedAt, now = now),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
internal fun FulfillmentLine(order: Order) {
    IconLine(order.fulfillment.icon ?: return, fulfillmentText(order) ?: return)
}

@Composable
private fun PaymentLine(order: Order) {
    val isPending = order.payment.needsAction
    IconLine(if (isPending) Res.drawable.circle_alert else Res.drawable.wallet, paymentText(order) ?: return, isPending)
}

@Composable
private fun IconLine(icon: DrawableResource, text: String, isStrong: Boolean = false) {
    val color = if (isStrong) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp), tint = color)
        Text(
            text,
            color = color,
            fontWeight = if (isStrong) DesignTokens.fontWeightSemibold else null,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
