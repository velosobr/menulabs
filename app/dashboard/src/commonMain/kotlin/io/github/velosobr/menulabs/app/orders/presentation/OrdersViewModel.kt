package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_DELAY_MILLIS = 5_000L
private val clockInterval = 15.seconds

/**
 * @param chosenFilter Only applies while it has orders.
 * @param openOrderId What the person opened.
 * @param suggestedOrderId What a wide screen shows while nothing is open.
 */
data class OrdersState(
    val feed: OrderFeedState,
    val now: Instant,
    private val chosenFilter: OrderFilter = OrderFilter.ALL,
    private val openOrderId: String? = null,
    private val suggestedOrderId: String? = null,
) {
    val orders: List<Order> = (feed as? OrderFeedState.Following)?.orders.orEmpty()
    val counts: Map<OrderFilter, Int> = OrderFilter.entries.associateWith { orders.count(it::includes) }.filterValues { it > 0 }
    val filter: OrderFilter = chosenFilter.takeIf { it in counts } ?: OrderFilter.ALL
    val shownOrders: List<Order> = orders.filter(filter::includes)
    val openOrder: Order? = orders.find { it.id == openOrderId }
    val orderBeside: Order? = openOrder ?: orders.find { it.id == suggestedOrderId } ?: orders.firstOrNull()
}

sealed interface OrdersAction {
    data object OnRetryClick : OrdersAction
    data object OnCloseOrderClick : OrdersAction
    data class OnFilterClick(val filter: OrderFilter) : OrdersAction
    data class OnOrderClick(val orderId: String) : OrdersAction
}

class OrdersViewModel(private val feed: OrderFeed, private val clock: Clock = Clock.System) : ViewModel() {

    private val filter = MutableStateFlow(OrderFilter.ALL)
    private val openOrderId = MutableStateFlow<String?>(null)
    private var suggestedOrderId: String? = null

    val state: StateFlow<OrdersState> = channelFlow {
        launch { feed.follow() }
        combine(feed.state, currentTimes(), filter, openOrderId, ::stateOf).collect { send(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_DELAY_MILLIS), OrdersState(feed.state.value, clock.now()))

    fun onAction(action: OrdersAction) {
        when (action) {
            OrdersAction.OnRetryClick -> feed.retry()
            OrdersAction.OnCloseOrderClick -> openOrderId.value = null
            is OrdersAction.OnFilterClick -> filter.value = action.filter
            is OrdersAction.OnOrderClick -> openOrderId.value = action.orderId
        }
    }

    private fun stateOf(feed: OrderFeedState, now: Instant, filter: OrderFilter, openOrderId: String?): OrdersState {
        val state = OrdersState(feed, now, filter, openOrderId, suggestedOrderId)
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
