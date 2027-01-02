package io.github.velosobr.menulabs.app.orders.presentation

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.ChangeResult
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.isDone
import io.github.velosobr.menulabs.app.orders.domain.nextAction
import io.github.velosobr.menulabs.app.orders.domain.wayOut
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val shortestPause = 1.seconds

/**
 * @param sending What each order is waiting for.
 * @param question Waits for the person to confirm.
 * @param changedOrderId The open order, when someone else changed it first.
 * @param finishedOrder The open order, after this person ended it.
 */
data class OrderChangesState(
    val sending: Map<String, OrderAction> = emptyMap(),
    val question: ChangeRequest? = null,
    val changedOrderId: String? = null,
    val finishedOrder: Order? = null,
)

/** @param event What someone else did, when that is the reason. */
data class OrderFailure(val request: ChangeRequest, val kind: Kind, val error: ApiError? = null, val event: OrderEvent? = null) {

    enum class Kind { NOT_DONE, CHANGED_ELSEWHERE, REFUSED, UNANSWERED }

    val canTryAgain: Boolean = kind != Kind.CHANGED_ELSEWHERE && (error == null || error == ApiError.TOO_MANY_REQUESTS)
}

internal class OrderChanges(
    private val changer: OrderChanger,
    private val feed: OrderFeed,
    private val scope: CoroutineScope,
    private val isOnScreen: (orderId: String) -> Boolean,
) {

    private val _state = MutableStateFlow(OrderChangesState())
    val state = _state.asStateFlow()

    private val _failures = Channel<OrderFailure>(Channel.BUFFERED)
    val failures = _failures.receiveAsFlow()

    init {
        scope.launch { feed.changes.collect(::dropOldQuestion) }
    }

    fun start(request: ChangeRequest) {
        if (request.orderId in state.value.sending) return
        if (request.action.needsConfirmation) _state.update { it.copy(question = request) } else send(request)
    }

    fun explain(cancellation: Cancellation) = _state.update { it.copy(question = it.question?.copy(cancellation = cancellation)) }

    fun dismissQuestion() = _state.update { it.copy(question = null) }

    fun send(request: ChangeRequest) {
        val id = request.orderId
        if (id in state.value.sending || !request.isComplete) return
        if (feed.state.value.disconnectedSince != null) {
            _state.update { it.copy(question = null) }
            _failures.trySend(OrderFailure(request, OrderFailure.Kind.NOT_DONE))
            return
        }
        _state.update { it.copy(sending = it.sending + (id to request.action), question = null, changedOrderId = null) }
        scope.launch {
            val pause = launch { delay(shortestPause) }
            val result = resultOf(request)
            finish(request, result)
            if (result.hasChangedOrder) pause.join() else pause.cancel()
            _state.update { it.copy(sending = it.sending - id) }
        }
    }

    fun forgetOpenOrder() = _state.update { it.copy(changedOrderId = null, finishedOrder = null) }

    private suspend fun resultOf(request: ChangeRequest): ChangeResult = channelFlow {
        launch(start = CoroutineStart.UNDISPATCHED) {
            send(ChangeResult.Done(feed.changes.first { it.id == request.orderId && request.action.isDone(it) }))
        }
        send(changer.change(request))
    }.first()

    private fun finish(request: ChangeRequest, result: ChangeResult) {
        when (result) {
            is ChangeResult.Done -> keep(result.order)
            is ChangeResult.NotDone -> {
                keep(result.order)
                _failures.trySend(OrderFailure(request, OrderFailure.Kind.NOT_DONE))
            }
            is ChangeResult.ChangedElsewhere -> {
                result.order?.let(::keep)
                tellChange(request, result.order)
            }
            is ChangeResult.Refused -> _failures.trySend(OrderFailure(request, OrderFailure.Kind.REFUSED, result.error))
            ChangeResult.Unanswered -> _failures.trySend(OrderFailure(request, OrderFailure.Kind.UNANSWERED))
        }
    }

    private fun keep(order: Order) {
        feed.update(order)
        if (!order.isOpen && isOnScreen(order.id)) _state.update { it.copy(finishedOrder = order) }
    }

    private fun dropOldQuestion(order: Order) {
        val question = state.value.question?.takeIf { it.orderId == order.id && it.action != order.nextAction && it.action != order.wayOut } ?: return
        dismissQuestion()
        if (!question.action.isDone(order)) tellChange(question, order)
    }

    private fun tellChange(request: ChangeRequest, order: Order?) {
        if (order != null && isOnScreen(order.id)) {
            _state.update { it.copy(changedOrderId = order.id) }
        } else {
            _failures.trySend(OrderFailure(request, OrderFailure.Kind.CHANGED_ELSEWHERE, event = order?.events?.lastOrNull()))
        }
    }
}

/** Then another button takes the place of the one that was touched. */
private val ChangeResult.hasChangedOrder: Boolean
    get() = this is ChangeResult.Done || this is ChangeResult.ChangedElsewhere

private val OrderAction.needsConfirmation: Boolean
    get() = this == OrderAction.CONFIRM_PIX || this == OrderAction.MARK_REFUNDED || needsReason

internal val OrderFeedState.disconnectedSince: Instant?
    get() = (this as? OrderFeedState.Following)?.disconnectedSince
