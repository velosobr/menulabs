package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.ObserveAsEvents
import io.github.velosobr.menulabs.app.core.presentation.component.ActionIconButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.FilterRow
import io.github.velosobr.menulabs.app.core.presentation.component.ListDetail
import io.github.velosobr.menulabs.app.core.presentation.component.LoadingCards
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.core.presentation.isWindowWide
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.orders_title
import io.github.velosobr.menulabs.app.resources.store
import io.github.velosobr.menulabs.app.resources.stores_title
import io.github.velosobr.menulabs.app.resources.try_again
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val loadingWidth = 440.dp

@Serializable
data class OrdersRoute(val storeId: String)

@Composable
fun OrdersRoot(
    storeId: String,
    seenOrders: SeenOrders,
    onStoresClick: () -> Unit,
    viewModel: OrdersViewModel = koinViewModel { parametersOf(storeId, seenOrders) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.onAction(OrdersAction.OnShown)
        onStopOrDispose { viewModel.onAction(OrdersAction.OnHidden) }
    }
    val quickNotices = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.failures) { failure ->
        scope.launch { if (quickNotices.show(failure)) viewModel.onAction(OrdersAction.OnConfirmClick(failure.request)) }
    }
    OrdersScreen(state, viewModel::onAction, onStoresClick, quickNotices)
}

/** Returns whether the person wants to try again. */
private suspend fun SnackbarHostState.show(failure: OrderFailure): Boolean {
    val text = failureText(failure)
    val actionLabel = if (failure.canTryAgain) getString(Res.string.try_again) else null
    currentSnackbarData?.dismiss()
    return showSnackbar(text, actionLabel, duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed
}

@Composable
fun OrdersScreen(
    state: OrdersState,
    onAction: (OrdersAction) -> Unit,
    onStoresClick: () -> Unit = {},
    quickNotices: SnackbarHostState = remember { SnackbarHostState() },
) {
    val topBar = @Composable {
        TopBar(stringResource(Res.string.orders_title)) {
            ActionIconButton(Res.drawable.store, stringResource(Res.string.stores_title), onStoresClick)
        }
    }
    if (state.waitingOrders.isNotEmpty()) ScreenKeptOn()
    if (state.orders.isEmpty() && state.openOrder == null) {
        Column {
            topBar()
            NoOrders(state, onRetryClick = { onAction(OrdersAction.OnRetryClick) })
        }
        return
    }
    val onFailure = rememberFailureNotice(quickNotices)
    ListDetail(
        isDetailOpen = state.openOrder != null,
        isBesideAlwaysFull = true,
        topBar = topBar,
        list = { hasDetailBeside ->
            if (hasDetailBeside) OrderList(state, hasDetailBeside = true, onAction) else WithQuickNotices(quickNotices) { OrderList(state, hasDetailBeside = false, onAction) }
        },
        detail = { isAlone ->
            if (isAlone) {
                state.openOrder?.let { OrderAlone(it, state, onAction, quickNotices, onFailure) { Notices(state, onAction, Modifier.sideMargin()) } }
            } else {
                state.orderBeside?.let { OrderBeside(it, state, onAction, quickNotices, onFailure) }
            }
        },
    )
    OrderQuestion(state, onAction)
}

@Composable
private fun rememberFailureNotice(quickNotices: SnackbarHostState): (StringResource) -> Unit {
    val scope = rememberCoroutineScope()
    return { text -> scope.launch { quickNotices.showSnackbar(getString(text)) } }
}

/** Android never turns the screen off again when this is still active as the app comes back to the front. */
@Composable
private fun ScreenKeptOn() {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (lifecycle == Lifecycle.State.RESUMED) Box(Modifier.keepScreenOn())
}

@Composable
private fun NoOrders(state: OrdersState, onRetryClick: () -> Unit) {
    when (val feed = state.feed) {
        OrderFeedState.Loading -> LoadingCards(Modifier.sideMargin().widthIn(max = loadingWidth).padding(top = DesignTokens.space1))
        is OrderFeedState.Failed -> OrdersFailure(feed.error, onRetryClick)
        is OrderFeedState.Following -> {
            feed.disconnectedSince?.let { DisconnectedNotice(it, Modifier.sideMargin()) }
            OrdersEmpty()
        }
    }
}

@Composable
private fun Notices(state: OrdersState, onAction: (OrdersAction) -> Unit, modifier: Modifier = Modifier) {
    state.waitingOrders.firstOrNull()?.let { NewOrderNotice(state.waitingOrders, onClick = { onAction(OrdersAction.OnOrderClick(it.id)) }, modifier) }
    (state.feed as? OrderFeedState.Following)?.disconnectedSince?.let { DisconnectedNotice(it, modifier) }
}

@Composable
private fun OrderList(state: OrdersState, hasDetailBeside: Boolean, onAction: (OrdersAction) -> Unit) {
    val margin = if (hasDetailBeside) Modifier else Modifier.sideMargin()
    if (state.orders.isEmpty()) {
        OrdersEmpty()
        return
    }
    Column {
        val areNoticesFixed = !isFontLarge()
        if (areNoticesFixed) Notices(state, onAction, margin)
        LazyColumn(
            state = rememberListState(state),
            contentPadding = PaddingValues(top = DesignTokens.space1, bottom = DesignTokens.space5 + if (hasDetailBeside) 0.dp else bottomInset()),
            verticalArrangement = Arrangement.spacedBy(if (hasDetailBeside) DesignTokens.space2 else DesignTokens.space3),
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            item(key = OrderFilter.ALL) {
                if (!areNoticesFixed) Column { Notices(state, onAction, margin) }
                OrderFilters(state, onAction, margin)
            }
            items(state.shownOrders, key = { it.id }) { order ->
                val onClick = { onAction(OrdersAction.OnOrderClick(order.id)) }
                if (hasDetailBeside) {
                    OrderRow(order, state.now, isSelected = order.id == state.orderBeside?.id, onClick)
                } else {
                    OrderCard(order, state.now, onClick, margin, action = cardAction(order, state, onAction))
                }
            }
        }
    }
}

private fun cardAction(order: Order, state: OrdersState, onAction: (OrdersAction) -> Unit): (@Composable (Modifier) -> Unit)? {
    val action = state.actionOf(order) ?: return null
    return { modifier ->
        OrderActionButton(
            order = order,
            action = action,
            state = state,
            onAction = onAction,
            modifier = modifier,
            style = if (order.id == state.shownOrders.first().id) ActionStyle.PRIMARY else ActionStyle.SECONDARY,
            isOnCard = true,
        )
    }
}

@Composable
private fun rememberListState(state: OrdersState): LazyListState {
    val listState = rememberLazyListState()
    val newest = state.shownOrders.first().id
    var shownFilter by remember { mutableStateOf(state.filter) }
    var newestOrder by remember { mutableStateOf(newest) }
    SideEffect {
        if (state.filter != shownFilter || (newest != newestOrder && !listState.canScrollBackward)) listState.requestScrollToItem(0)
        shownFilter = state.filter
        newestOrder = newest
    }
    return listState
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

@Composable
private fun bottomInset(): Dp = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()

@Composable
private fun Modifier.sideMargin(): Modifier = padding(horizontal = if (isWindowWide()) DesignTokens.space5 else DesignTokens.space4)
