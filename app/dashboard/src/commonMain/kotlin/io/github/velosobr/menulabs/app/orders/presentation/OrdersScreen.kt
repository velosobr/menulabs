package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.LoadingCards
import io.github.velosobr.menulabs.app.core.presentation.forFontScale
import io.github.velosobr.menulabs.app.core.presentation.wideWidth
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.orders_title
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val listWidth = 440.dp

@Serializable
data class OrdersRoute(val storeId: String)

@Composable
fun OrdersRoot(storeId: String, viewModel: OrdersViewModel = koinViewModel { parametersOf(storeId) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrdersScreen(state, viewModel::onAction)
}

@Composable
fun OrdersScreen(state: OrdersState, onAction: (OrdersAction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isWide = maxWidth.forFontScale() >= wideWidth
        Column {
            TopBar(stringResource(Res.string.orders_title))
            when (val feed = state.feed) {
                OrderFeedState.Loading -> LoadingCards(Modifier.listSize(isWide).padding(top = DesignTokens.space1))
                is OrderFeedState.Failed -> OrdersFailure(feed.error, onRetryClick = { onAction(OrdersAction.OnRetryClick) })
                is OrderFeedState.Following -> OrdersFollowing(feed, state.now, isWide)
            }
        }
    }
}

@Composable
private fun OrdersFollowing(feed: OrderFeedState.Following, now: Instant, isWide: Boolean) {
    Column {
        feed.disconnectedSince?.let { DisconnectedNotice(it, Modifier.listSize(isWide)) }
        if (feed.orders.isEmpty()) OrdersEmpty() else OrderList(feed.orders, now, isWide)
    }
}

@Composable
private fun OrderList(orders: List<Order>, now: Instant, isWide: Boolean) {
    val listState = rememberLazyListState()
    var newestOrder by remember { mutableStateOf(orders.first().id) }
    SideEffect {
        if (orders.first().id != newestOrder) {
            newestOrder = orders.first().id
            if (!listState.canScrollBackward) listState.requestScrollToItem(0)
        }
    }
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal).asPaddingValues()
    val direction = LocalLayoutDirection.current
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(direction),
            top = DesignTokens.space1,
            end = insets.calculateEndPadding(direction),
            bottom = insets.calculateBottomPadding() + DesignTokens.space5,
        ),
        verticalArrangement = Arrangement.spacedBy(if (isWide) DesignTokens.space2 else DesignTokens.space3),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(orders, key = { it.id }) { order ->
            if (isWide) OrderRow(order, now, Modifier.listSize(isWide)) else OrderCard(order, now, Modifier.listSize(isWide))
        }
    }
}

private fun Modifier.listSize(isWide: Boolean): Modifier =
    if (isWide) {
        padding(horizontal = DesignTokens.space5).widthIn(max = listWidth).fillMaxWidth()
    } else {
        padding(horizontal = DesignTokens.space4).fillMaxWidth()
    }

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
