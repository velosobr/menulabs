package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.domain.waitingToBeSeen
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_DELAY_MILLIS = 5_000L
private val clockInterval = 15.seconds
private val ringInterval = 4.seconds

/**
 * @param chosenFilter Only applies while it has orders.
 * @param openOrderId What the person opened.
 * @param suggestedOrderId What a wide screen shows while nothing is open.
 * @param seenIds The orders that no longer ring.
 */
data class OrdersState(
    val feed: OrderFeedState,
    val now: Instant,
    private val chosenFilter: OrderFilter = OrderFilter.ALL,
    private val openOrderId: String? = null,
    private val suggestedOrderId: String? = null,
    private val seenIds: Set<String> = emptySet(),
) {
    val orders: List<Order> = feed.orders
    val counts: Map<OrderFilter, Int> = OrderFilter.entries.associateWith { orders.count(it::includes) }.filterValues { it > 0 }
    val filter: OrderFilter = chosenFilter.takeIf { it in counts } ?: OrderFilter.ALL
    val shownOrders: List<Order> = orders.filter(filter::includes)
    val waitingOrders: List<Order> = orders.waitingToBeSeen(seenIds)
    val openOrder: Order? = orders.find { it.id == openOrderId }
    val orderBeside: Order? = openOrder ?: orders.find { it.id == suggestedOrderId } ?: orders.firstOrNull()
}

sealed interface OrdersAction {
    data object OnHidden : OrdersAction
    data object OnRetryClick : OrdersAction
    data object OnShown : OrdersAction
    data object OnCloseOrderClick : OrdersAction
    data class OnFilterClick(val filter: OrderFilter) : OrdersAction
    data class OnOrderClick(val orderId: String) : OrdersAction
}

class OrdersViewModel(
    private val feed: OrderFeed,
    private val seenOrders: SeenOrders,
    private val alertSound: AlertSound,
    private val clock: Clock = Clock.System,
) : ViewModel() {

    private val filter = MutableStateFlow(OrderFilter.ALL)
    private val openOrderId = MutableStateFlow<String?>(null)
    private var suggestedOrderId: String? = null
    private val isOnScreen = MutableStateFlow(false)

    val state: StateFlow<OrdersState> = channelFlow {
        launch { feed.follow() }
        combine(feed.state, currentTimes(), filter, openOrderId, seenOrders.ids, ::stateOf).collect { send(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_DELAY_MILLIS), OrdersState(feed.state.value, clock.now()))

    init {
        viewModelScope.launch {
            combine(isOnScreen, feed.state, seenOrders.ids) { isOnScreen, feed, seenIds -> isOnScreen && feed.orders.waitingToBeSeen(seenIds).isNotEmpty() }
                .distinctUntilChanged()
                .collectLatest { isWaiting -> if (isWaiting) ring() }
        }
    }

    fun onAction(action: OrdersAction) {
        when (action) {
            OrdersAction.OnHidden -> isOnScreen.value = false
            OrdersAction.OnRetryClick -> feed.retry()
            OrdersAction.OnShown -> isOnScreen.value = true
            OrdersAction.OnCloseOrderClick -> openOrderId.value = null
            is OrdersAction.OnFilterClick -> filter.value = action.filter
            is OrdersAction.OnOrderClick -> {
                seenOrders.add(action.orderId)
                openOrderId.value = action.orderId
            }
        }
    }

    private suspend fun ring(): Nothing {
        while (true) {
            coroutineScope {
                launch { alertSound.play() }
                delay(ringInterval)
            }
        }
    }

    private fun stateOf(feed: OrderFeedState, now: Instant, filter: OrderFilter, openOrderId: String?, seenIds: Set<String>): OrdersState {
        val state = OrdersState(feed, now, filter, openOrderId, suggestedOrderId, seenIds)
        suggestedOrderId = state.orderBeside?.id
        return state
    }

    private fun currentTimes() = flow {
        while (true) {
            emit(clock.now())
            delay(clockInterval)
        }
    }
}

private val OrderFeedState.orders: List<Order>
    get() = (this as? OrderFeedState.Following)?.orders.orEmpty()
