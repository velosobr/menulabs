package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.order_item
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val LARGE_FONT_SCALE = 1.5f

@Composable
internal fun OrderCard(order: Order, now: Instant, modifier: Modifier = Modifier) {
    Surface(shape = MaterialTheme.shapes.large, shadowElevation = 1.dp, modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(DesignTokens.space2),
            modifier = Modifier.semantics(mergeDescendants = true) {}.padding(DesignTokens.space4),
        ) {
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
            Column {
                order.items.forEach { Text(stringResource(Res.string.order_item, it.quantity, it.productName)) }
            }
            FulfillmentLine(order)
        }
    }
}

@Composable
private fun CustomerAndTotal(order: Order) {
    val total = formatMoney(order.total, order.currency)
    val style = MaterialTheme.typography.titleMedium
    if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) {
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
internal fun OrderRow(order: Order, now: Instant, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(20.dp), modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .semantics(mergeDescendants = true) {}
                .heightIn(min = 76.dp)
                .padding(horizontal = DesignTokens.space4, vertical = 14.dp),
        ) {
            Text(order.number.toString(), Modifier.widthIn(min = 42.dp), style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f)) {
                Text(
                    order.customerName.orEmpty(),
                    fontWeight = DesignTokens.fontWeightSemibold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                fulfillmentText(order)?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(DesignTokens.space1)) {
                StatusTag(order.status)
                ElapsedTime(order, now)
            }
        }
    }
}

@Composable
private fun StatusTag(status: OrderStatus) {
    val label = status.label ?: return
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(DesignTokens.radiusPill),
        color = if (status.needsAction) colors.tertiaryContainer else colors.surfaceContainer,
        contentColor = if (status.needsAction) colors.onTertiaryContainer else colors.onSurface,
    ) {
        Text(
            stringResource(label),
            Modifier.padding(horizontal = 10.dp, vertical = DesignTokens.space1),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
        )
    }
}

@Composable
private fun ElapsedTime(order: Order, now: Instant) {
    Text(
        elapsedText(since = order.placedAt, now = now),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun FulfillmentLine(order: Order) {
    val text = fulfillmentText(order) ?: return
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        order.fulfillment.icon?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(20.dp), tint = color) }
        Text(text, color = color, style = MaterialTheme.typography.bodyMedium)
    }
}
