package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.LocalHasMapApps
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.Section
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.core.presentation.formatMoney
import io.github.velosobr.menulabs.app.core.presentation.formatPhone
import io.github.velosobr.menulabs.app.core.presentation.noticeColors
import io.github.velosobr.menulabs.app.core.presentation.openFirst
import io.github.velosobr.menulabs.app.core.presentation.timeOfDayText
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.chatLink
import io.github.velosobr.menulabs.app.orders.domain.mapLinks
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.map
import io.github.velosobr.menulabs.app.resources.map_pin
import io.github.velosobr.menulabs.app.resources.message_circle
import io.github.velosobr.menulabs.app.resources.message_square_text
import io.github.velosobr.menulabs.app.resources.order_chat
import io.github.velosobr.menulabs.app.resources.order_chat_failed
import io.github.velosobr.menulabs.app.resources.order_customer
import io.github.velosobr.menulabs.app.resources.order_item
import io.github.velosobr.menulabs.app.resources.order_items
import io.github.velosobr.menulabs.app.resources.order_log
import io.github.velosobr.menulabs.app.resources.order_map
import io.github.velosobr.menulabs.app.resources.order_map_failed
import io.github.velosobr.menulabs.app.resources.order_note
import io.github.velosobr.menulabs.app.resources.order_subtotal
import io.github.velosobr.menulabs.app.resources.order_total
import io.github.velosobr.menulabs.app.resources.payment_confirmed
import io.github.velosobr.menulabs.app.resources.payment_pending
import io.github.velosobr.menulabs.app.resources.payment_refund
import io.github.velosobr.menulabs.app.resources.payment_refunded
import io.github.velosobr.menulabs.app.resources.phone
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val logTimeWidth = 56.dp

@Composable
internal fun CustomerSection(order: Order, onFailure: (StringResource) -> Unit) {
    Section(order.customerName ?: stringResource(Res.string.order_customer)) {
        order.customer?.phone?.let { ContactLine(Res.drawable.phone, formatPhone(it)) }
        val address = order.address
        if (address == null) {
            order.fulfillment.icon?.let { icon -> order.fulfillment.place?.let { ContactLine(icon, stringResource(it)) } }
        } else {
            ContactLine(Res.drawable.map_pin, addressText(address))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
            order.customer?.phone?.let { ChatButton(it, order, onFailure) }
            address?.let { MapButton(it, onFailure) }
        }
    }
}

@Composable
private fun ChatButton(phone: String, order: Order, onFailure: (StringResource) -> Unit) {
    val message = customerMessage(order)
    LinkButton(Res.string.order_chat, Res.drawable.message_circle, links = { listOf(chatLink(phone, message)) }, onFailure = { onFailure(Res.string.order_chat_failed) })
}

@Composable
private fun MapButton(address: Address, onFailure: (StringResource) -> Unit) {
    val hasMapApps = LocalHasMapApps.current
    LinkButton(Res.string.order_map, Res.drawable.map, links = { mapLinks(address, hasMapApps) }, onFailure = { onFailure(Res.string.order_map_failed) })
}

@Composable
private fun LinkButton(text: StringResource, icon: DrawableResource, links: () -> List<String>, onFailure: () -> Unit) {
    val system = LocalUriHandler.current
    ActionButton(
        text = stringResource(text),
        onClick = { if (!system.openFirst(links())) onFailure() },
        style = ActionStyle.OUTLINE,
        icon = icon,
        isCompact = true,
    )
}

@Composable
private fun ContactLine(icon: DrawableResource, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(painterResource(icon), contentDescription = null, Modifier.padding(top = 2.dp).size(20.dp))
        Text(text)
    }
}

@Composable
internal fun ItemsSection(order: Order) {
    Section(stringResource(Res.string.order_items)) {
        order.items.forEach { Item(it, order.currency) }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AmountLine(stringResource(Res.string.order_subtotal), formatMoney(order.subtotal, order.currency))
            order.fulfillment.label?.let { AmountLine(stringResource(it), deliveryFeeText(order)) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            AmountLine(stringResource(Res.string.order_total), formatMoney(order.total, order.currency), isTotal = true)
        }
    }
}

@Composable
private fun Item(item: OrderItem, currency: String) {
    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space3)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(Res.string.order_item, item.quantity, item.productName), fontWeight = DesignTokens.fontWeightSemibold)
                val choices = choicesText(item)
                if (choices.isNotEmpty()) SecondaryText(choices)
            }
            Text(formatMoney(item.total, currency), fontWeight = DesignTokens.fontWeightSemibold)
        }
        item.note?.takeIf { it.isNotBlank() }?.let { ItemNote(it) }
    }
}

@Composable
private fun ItemNote(text: String) {
    val colors = MaterialTheme.noticeColors
    Surface(shape = MaterialTheme.shapes.medium, color = colors.warning, contentColor = colors.onWarning, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = DesignTokens.space3), Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(Res.drawable.message_square_text), contentDescription = null, Modifier.size(20.dp))
            Column {
                Text(stringResource(Res.string.order_note), style = MaterialTheme.typography.labelLarge)
                Text(text)
            }
        }
    }
}

@Composable
private fun AmountLine(label: String, amount: String, isTotal: Boolean = false) {
    val style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
    val color = if (isTotal) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Text(label, color = color, style = style)
        Text(amount, color = color, style = style)
    }
}

@Composable
internal fun PaymentSection(order: Order) {
    val payment = order.payment
    val situation = payment.situation
    Section(
        title = stringResource(payment.method.label),
        trailing = situation?.let { { Tag(stringResource(it.text), style = it.style) } },
    ) {
        paymentNote(order)?.let { Text(it) }
    }
}

private class PaymentSituation(val text: StringResource, val style: TagStyle)

private val Payment.situation: PaymentSituation?
    get() = when {
        isRefundDue -> PaymentSituation(Res.string.payment_refund, TagStyle.ATTENTION)
        status == PaymentStatus.PENDING -> PaymentSituation(Res.string.payment_pending, TagStyle.ATTENTION)
        status == PaymentStatus.CONFIRMED -> PaymentSituation(Res.string.payment_confirmed, TagStyle.POSITIVE)
        status == PaymentStatus.REFUNDED -> PaymentSituation(Res.string.payment_refunded, TagStyle.NEUTRAL)
        else -> null
    }

@Composable
internal fun LogSection(order: Order) {
    Section(stringResource(Res.string.order_log)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            order.events.forEach { event ->
                eventText(event, order)?.let { text ->
                    Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(DesignTokens.space2)) {
                        SecondaryText(timeOfDayText(event.at), Modifier.widthIn(min = logTimeWidth))
                        Text(text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecondaryText(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
}
