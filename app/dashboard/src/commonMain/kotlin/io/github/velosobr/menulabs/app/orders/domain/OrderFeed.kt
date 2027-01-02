package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val unnoticedDisconnection = 3.seconds
private val stableConnection = 10.seconds

private val definitiveErrors =
    setOf(ApiError.APP_UPDATE_REQUIRED, ApiError.UNAUTHORIZED, ApiError.FORBIDDEN, ApiError.STORE_BLOCKED, ApiError.NOT_FOUND)

sealed interface OrderFeedState {
    data object Loading : OrderFeedState
    data class Following(val orders: List<Order>, val disconnectedSince: Instant?) : OrderFeedState
    data class Failed(val error: ApiError) : OrderFeedState
}

class OrderFeed(
    private val dataSource: OrderDataSource,
    private val storeId: String,
    private val clock: Clock = Clock.System,
    random: Random = Random,
) {

    private val _state = MutableStateFlow<OrderFeedState>(OrderFeedState.Loading)
    val state = _state.asStateFlow()

    /** Every version that arrives, also of an order that ended. Nothing is kept for who comes later. */
    val changes get() = _changes.asSharedFlow()
    private val _changes = MutableSharedFlow<Order>(extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val openOrders = mutableMapOf<String, Order>()
    private val latestVersions = mutableMapOf<String, Long>()
    private var cursor: String? = null
    private var isCursorFresh = false
    private var lastContact: Instant? = null
    private var disconnectedSince: Instant? = null
    private var disconnectionNotice: Job? = null
    private val reconnectionDelay = ReconnectionDelay(random)
    private val retryRequests = Channel<Unit>(Channel.CONFLATED)

    suspend fun follow(): Unit = coroutineScope {
        reconnectionDelay.reset()
        noticeDisconnection()
        while (true) {
            val end = cursor?.let { followChanges(it) } ?: loadQueue() ?: continue
            if (end.error in definitiveErrors) {
                disconnectionNotice?.cancel()
                _state.value = OrderFeedState.Failed(end.error)
                retryRequests.receive()
                reconnectionDelay.reset()
                continue
            }
            if (end.error == ApiError.CURSOR_EXPIRED || end.error == ApiError.INVALID_RESPONSE) {
                val isWorthReloadingNow = cursor != null && !isCursorFresh
                cursor = null
                if (isWorthReloadingNow) continue
            }
            if (lastContact == null) _state.value = OrderFeedState.Failed(end.error)
            noticeDisconnection()
            withTimeoutOrNull(reconnectionDelay.next(atLeast = end.retryAfter)) { retryRequests.receive() }
        }
    }

    fun retry() {
        _state.update { if (it is OrderFeedState.Failed) OrderFeedState.Loading else it }
        retryRequests.trySend(Unit)
    }

    private suspend fun loadQueue(): OrderSignal.Ended? = when (val result = dataSource.getQueue(storeId)) {
        is ApiResult.Failure -> OrderSignal.Ended(result.error, result.retryAfter ?: Duration.ZERO)
        is ApiResult.Success -> {
            openOrders.clear()
            latestVersions.clear()
            result.value.orders.forEach(::keep)
            cursor = result.value.cursor
            isCursorFresh = true
            noticeContact()
            null
        }
    }

    private suspend fun followChanges(start: String): OrderSignal.Ended {
        var end = OrderSignal.Ended(ApiError.NETWORK)
        var openedAt: Instant? = null
        var isWorking = false
        dataSource.followChanges(storeId, start).collect { signal ->
            when (signal) {
                is OrderSignal.Alive -> {
                    val opened = openedAt ?: clock.now().also { openedAt = it }
                    if (clock.now() - opened >= stableConnection) {
                        isWorking = true
                        isCursorFresh = false
                    }
                    noticeContact()
                }
                is OrderSignal.Changed -> {
                    isWorking = true
                    isCursorFresh = false
                    apply(signal.change)
                    noticeContact()
                }
                is OrderSignal.RetryTime -> reconnectionDelay.first = signal.wait
                is OrderSignal.Ended -> end = signal
            }
        }
        if (isWorking) reconnectionDelay.reset()
        return end
    }

    private fun apply(change: OrderChange) {
        keepIfNewer(change.order)
        cursor = change.cursor
    }

    /** For an order that came in another answer. */
    fun update(order: Order) {
        keepIfNewer(order)
        if (_state.value is OrderFeedState.Following) publishOrders()
    }

    private fun keepIfNewer(order: Order) {
        val known = latestVersions[order.id]
        if (known == null || order.version > known) keep(order)
    }

    private fun keep(order: Order) {
        latestVersions[order.id] = order.version
        if (order.isOpen) openOrders[order.id] = order else openOrders -= order.id
        _changes.tryEmit(order)
    }

    private fun noticeContact() {
        disconnectionNotice?.cancel()
        disconnectionNotice = null
        lastContact = clock.now()
        disconnectedSince = null
        publishOrders()
    }

    private fun CoroutineScope.noticeDisconnection() {
        if (lastContact == null || disconnectedSince != null || disconnectionNotice?.isActive == true) return
        disconnectionNotice = launch {
            delay(unnoticedDisconnection)
            disconnectedSince = lastContact
            publishOrders()
        }
    }

    private fun publishOrders() {
        _state.value = OrderFeedState.Following(openOrders.values.sortedByDescending { it.number }, disconnectedSince)
    }
}
