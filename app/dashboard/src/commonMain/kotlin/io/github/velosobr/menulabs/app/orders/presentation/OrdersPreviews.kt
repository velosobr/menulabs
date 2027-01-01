package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val previewTime = Instant.parse("2026-12-30T22:52:00Z")

private fun previewOrder(number: Int, status: OrderStatus, customer: String, neighborhood: String?, item: String, total: Long) = Order(
    id = "order-$number",
    version = 1,
    number = number,
    status = status,
    isOpen = true,
    placedAt = previewTime - (2 * (149 - number)).minutes,
    customerName = customer,
    fulfillment = if (neighborhood == null) Fulfillment.PICKUP else Fulfillment.DELIVERY,
    neighborhood = neighborhood,
    items = listOf(OrderItem(1, item)),
    currency = "BRL",
    total = total,
    payment = Payment(PaymentMethod.PIX, PaymentStatus.PENDING, changeFor = null, isRefundDue = false),
)

private val previewOrders = listOf(
    previewOrder(148, OrderStatus.RECEIVED, "Marina Souza", "Jardim América", "Duplo bacon", 6480),
    previewOrder(147, OrderStatus.RECEIVED, "Rafael Torres", null, "Brasa clássico", 5780),
    previewOrder(146, OrderStatus.ACCEPTED, "Dona Cida", "Vila Nova", "Combo brasa com fritas", 4790),
)

@Preview
@Composable
private fun FollowingPreview() = OrdersPreview(OrderFeedState.Following(previewOrders, disconnectedSince = null))

@Preview(widthDp = 1024)
@Composable
private fun DisconnectedPreview() = OrdersPreview(OrderFeedState.Following(previewOrders, disconnectedSince = previewTime))

@Preview
@Composable
private fun EmptyPreview() = OrdersPreview(OrderFeedState.Following(emptyList(), disconnectedSince = null))

@Preview
@Composable
private fun FailedPreview() = OrdersPreview(OrderFeedState.Failed(ApiError.NETWORK))

@Composable
private fun OrdersPreview(feed: OrderFeedState) {
    DashboardTheme {
        Surface(color = MaterialTheme.colorScheme.background) { OrdersScreen(OrdersState(feed, previewTime), onAction = {}) }
    }
}
