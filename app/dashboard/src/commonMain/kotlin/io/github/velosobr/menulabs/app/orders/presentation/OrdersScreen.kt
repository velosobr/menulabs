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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionIconButton
import io.github.velosobr.menulabs.app.core.presentation.component.FilterRow
import io.github.velosobr.menulabs.app.core.presentation.component.LoadingCards
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.forFontScale
import io.github.velosobr.menulabs.app.core.presentation.wideWidth
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.orders_title
import io.github.velosobr.menulabs.app.resources.store
import io.github.velosobr.menulabs.app.resources.stores_title
import kotlin.time.Instant
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val listWidth = 440.dp

@Serializable
data class OrdersRoute(val storeId: String)

@Composable
fun OrdersRoot(storeId: String, onStoresClick: () -> Unit, viewModel: OrdersViewModel = koinViewModel { parametersOf(storeId) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrdersScreen(state, viewModel::onAction, onStoresClick)
}

@Composable
fun OrdersScreen(state: OrdersState, onAction: (OrdersAction) -> Unit, onStoresClick: () -> Unit = {}) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isWide = maxWidth.forFontScale() >= wideWidth
        Column {
            TopBar(stringResource(Res.string.orders_title)) {
                ActionIconButton(Res.drawable.store, stringResource(Res.string.stores_title), onStoresClick)
            }
            when (val feed = state.feed) {
                OrderFeedState.Loading -> LoadingCards(Modifier.listSize(isWide).padding(top = DesignTokens.space1))
                is OrderFeedState.Failed -> OrdersFailure(feed.error, onRetryClick = { onAction(OrdersAction.OnRetryClick) })
                is OrderFeedState.Following -> OrdersFollowing(state, feed.disconnectedSince, isWide, onAction)
            }
        }
    }
}

@Composable
private fun OrdersFollowing(state: OrdersState, disconnectedSince: Instant?, isWide: Boolean, onAction: (OrdersAction) -> Unit) {
    Column {
        disconnectedSince?.let { DisconnectedNotice(it, Modifier.listSize(isWide)) }
        if (state.orders.isEmpty()) OrdersEmpty() else OrderList(state, isWide, onAction)
    }
}

@Composable
private fun OrderList(state: OrdersState, isWide: Boolean, onAction: (OrdersAction) -> Unit) {
    val orders = state.shownOrders
    val listState = rememberLazyListState()
    var shownFilter by remember { mutableStateOf(state.filter) }
    var newestOrder by remember { mutableStateOf(orders.first().id) }
    SideEffect {
        if (state.filter != shownFilter || (orders.first().id != newestOrder && !listState.canScrollBackward)) listState.requestScrollToItem(0)
        shownFilter = state.filter
        newestOrder = orders.first().id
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
        item { OrderFilters(state, onAction, Modifier.listSize(isWide)) }
        items(orders, key = { it.id }) { order ->
            if (isWide) OrderRow(order, state.now, Modifier.listSize(isWide)) else OrderCard(order, state.now, Modifier.listSize(isWide))
        }
    }
}

@Composable
private fun OrderFilters(state: OrdersState, onAction: (OrdersAction) -> Unit, modifier: Modifier) {
    val filters = state.counts.keys.toList()
    FilterRow(
        options = state.counts.map { (filter, count) -> stringResource(filter.label, count) },
        selected = filters.indexOf(state.filter),
        onSelect = { onAction(OrdersAction.OnFilterClick(filters[it])) },
        modifier = modifier,
    )
}

private fun Modifier.listSize(isWide: Boolean): Modifier =
    if (isWide) {
        padding(horizontal = DesignTokens.space5).widthIn(max = listWidth).fillMaxWidth()
    } else {
        padding(horizontal = DesignTokens.space4).fillMaxWidth()
    }
