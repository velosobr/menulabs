package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.domain.needsNewerApp
import io.github.velosobr.menulabs.app.orders.domain.nextAction
import io.github.velosobr.menulabs.app.orders.domain.waitingToBeSeen
import io.github.velosobr.menulabs.app.orders.domain.wayOut
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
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
 * @param changes Null while the server does not answer to them.
 */
data class OrdersState(
    val feed: OrderFeedState,
    val now: Instant,
    private val chosenFilter: OrderFilter = OrderFilter.ALL,
    private val openOrderId: String? = null,
    private val suggestedOrderId: String? = null,
    private val seenIds: Set<String> = emptySet(),
    private val changes: OrderChangesState? = null,
) {
    val orders: List<Order> = feed.orders
    val counts: Map<OrderFilter, Int> = OrderFilter.entries.associateWith { orders.count(it::includes) }.filterValues { it > 0 }
    val filter: OrderFilter = chosenFilter.takeIf { it in counts } ?: OrderFilter.ALL
    val shownOrders: List<Order> = orders.filter(filter::includes)
    val waitingOrders: List<Order> = orders.waitingToBeSeen(seenIds)
    val openOrder: Order? = orders.find { it.id == openOrderId } ?: changes?.finishedOrder?.takeIf { it.id == openOrderId }
    val orderBeside: Order? = openOrder ?: orders.find { it.id == suggestedOrderId } ?: orders.firstOrNull()
    val question: Pair<Order, ChangeRequest>? = changes?.question?.let { question -> orders.find { it.id == question.orderId }?.to(question) }
    val isConnected: Boolean = feed.disconnectedSince == null

    fun actionOf(order: Order): OrderAction? = if (changes == null) null else order.nextAction
    fun wayOutOf(order: Order): OrderAction? = if (changes == null) null else order.wayOut
    fun needsNewerApp(order: Order): Boolean = changes != null && order.needsNewerApp
    fun sendingOf(order: Order): OrderAction? = changes?.sending?.get(order.id)
    fun wasChangedElsewhere(order: Order): Boolean = changes?.changedOrderId == order.id
}

sealed interface OrdersAction {
    data object OnHidden : OrdersAction
    data object OnRetryClick : OrdersAction
    data object OnShown : OrdersAction
    data object OnCloseOrderClick : OrdersAction
    data object OnDismissQuestionClick : OrdersAction
    data class OnChangeClick(val request: ChangeRequest) : OrdersAction
    data class OnCancellationChange(val cancellation: Cancellation) : OrdersAction
    data class OnConfirmClick(val request: ChangeRequest) : OrdersAction
    data class OnFilterClick(val filter: OrderFilter) : OrdersAction
    data class OnOrderClick(val orderId: String) : OrdersAction
}

class OrdersViewModel(
    private val feed: OrderFeed,
    private val seenOrders: SeenOrders,
    private val alertSound: AlertSound,
    private val clock: Clock = Clock.System,
    changer: OrderChanger? = null,
) : ViewModel() {

    private val filter = MutableStateFlow(OrderFilter.ALL)
    private val openOrderId = MutableStateFlow<String?>(null)
    private var suggestedOrderId: String? = null
    private val isOnScreen = MutableStateFlow(false)
    private val changes = changer?.let { OrderChanges(it, feed, viewModelScope, isOnScreen = { id -> id == openOrderId.value }) }

    val failures: Flow<OrderFailure> = changes?.failures ?: emptyFlow()

    val state: StateFlow<OrdersState> = channelFlow {
        launch { feed.follow() }
        combine(
            combine(feed.state, currentTimes(), filter, ::Triple),
            openOrderId,
            seenOrders.ids,
            changes?.state ?: flowOf(null),
        ) { (feed, now, filter), openOrderId, seenIds, changes -> stateOf(feed, now, filter, openOrderId, seenIds, changes) }.collect { send(it) }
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
            OrdersAction.OnCloseOrderClick -> open(null)
            OrdersAction.OnDismissQuestionClick -> changes?.dismissQuestion()
            is OrdersAction.OnChangeClick -> changes?.start(action.request)
            is OrdersAction.OnCancellationChange -> changes?.explain(action.cancellation)
            is OrdersAction.OnConfirmClick -> changes?.send(action.request)
            is OrdersAction.OnFilterClick -> filter.value = action.filter
            is OrdersAction.OnOrderClick -> {
                seenOrders.add(action.orderId)
                open(action.orderId)
            }
        }
    }

    private fun open(orderId: String?) {
        if (orderId != openOrderId.value) changes?.forgetOpenOrder()
        openOrderId.value = orderId
    }

    private suspend fun ring(): Nothing {
        while (true) {
            coroutineScope {
                launch { alertSound.play() }
                delay(ringInterval)
            }
        }
    }

    private fun stateOf(
        feed: OrderFeedState,
        now: Instant,
        filter: OrderFilter,
        openOrderId: String?,
        seenIds: Set<String>,
        changes: OrderChangesState?,
    ): OrdersState {
        val state = OrdersState(feed, now, filter, openOrderId, suggestedOrderId, seenIds, changes)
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
