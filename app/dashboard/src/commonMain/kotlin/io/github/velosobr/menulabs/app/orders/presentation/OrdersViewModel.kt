package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_DELAY_MILLIS = 5_000L
private val clockInterval = 15.seconds

data class OrdersState(val feed: OrderFeedState, val now: Instant)

sealed interface OrdersAction {
    data object OnRetryClick : OrdersAction
}

class OrdersViewModel(private val feed: OrderFeed, private val clock: Clock = Clock.System) : ViewModel() {

    val state: StateFlow<OrdersState> = channelFlow {
        launch { feed.follow() }
        combine(feed.state, currentTimes(), ::OrdersState).collect { send(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_DELAY_MILLIS), OrdersState(feed.state.value, clock.now()))

    fun onAction(action: OrdersAction) {
        when (action) {
            OrdersAction.OnRetryClick -> feed.retry()
        }
    }

    private fun currentTimes() = flow {
        while (true) {
            emit(clock.now())
            delay(clockInterval)
        }
    }
}
