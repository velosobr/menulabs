package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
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
    source = OrderSource.STOREFRONT,
    status = status,
    nextStatuses = listOf(OrderStatus.PREPARING),
    cancellation = null,
    placedAt = previewTime - (2 * (149 - number)).minutes,
    customer = Customer(customer, "+5511900000001"),
    fulfillment = if (neighborhood == null) Fulfillment.PICKUP else Fulfillment.DELIVERY,
    address = neighborhood?.let { Address("Rua das Acácias", "120", "Apto 32", it, reference = null) },
    items = listOf(OrderItem(1, item, variantName = null, options = emptyList(), note = null, total = total)),
    currency = "BRL",
    subtotal = total,
    deliveryFee = 0,
    total = total,
    payment = Payment(PaymentMethod.PIX, PaymentStatus.PENDING, nextStatuses = emptyList(), changeFor = null, isRefundDue = false),
    trackingUrl = "https://menulabs.example/brasa-27/orders/example",
    events = emptyList(),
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
