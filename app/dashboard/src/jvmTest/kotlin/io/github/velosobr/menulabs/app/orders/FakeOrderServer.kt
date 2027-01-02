package io.github.velosobr.menulabs.app.orders

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderChange
import io.github.velosobr.menulabs.app.orders.domain.OrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderSignal
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull

class FakeOrderServer(private val clock: Clock) : OrderDataSource {

    data class Request(val at: Instant, val cursor: String?)

    val requests = mutableListOf<Request>()
    val waits get() = requests.zipWithNext { previous, next -> next.at - previous.at }

    private data class Situation(val changes: List<Order>, val refusal: OrderSignal.Ended?, val connection: Int)

    private val situation = MutableStateFlow(Situation(emptyList(), refusal = null, connection = 0))
    private var oldestCursor = 0

    fun save(vararg orders: Order) = change { it.copy(changes = it.changes + orders) }

    fun refuse(error: ApiError, retryAfter: Int = 0) = change { it.copy(refusal = OrderSignal.Ended(error, retryAfter.seconds)) }

    fun accept() = change { it.copy(refusal = null) }

    fun dropConnections() = change { it.copy(connection = it.connection + 1) }

    fun forgetChanges() {
        oldestCursor = situation.value.changes.size
    }

    val changeRequests = mutableListOf<ChangeRequest>()
    var canReadOrders = true

    /** How the server answers to a change. By default, it works. */
    var onChange: suspend (ChangeRequest) -> ApiResult<Order> = { ApiResult.Success(apply(it)) }

    fun apply(request: ChangeRequest): Order = latest(request.orderId).after(request.action).copy(cancellation = request.cancellation).also { save(it) }

    fun latest(orderId: String): Order = situation.value.changes.filter { it.id == orderId }.maxBy { it.version }

    override suspend fun getOrder(storeId: String, orderId: String): ApiResult<Order> =
        if (canReadOrders) ApiResult.Success(latest(orderId)) else ApiResult.Failure(ApiError.NETWORK)

    override suspend fun changeOrder(storeId: String, request: ChangeRequest): ApiResult<Order> {
        changeRequests += request
        return onChange(request)
    }

    override suspend fun getQueue(storeId: String): ApiResult<OrderQueue> {
        receive(cursor = null)
        val (changes, refusal) = situation.value
        if (refusal != null) return ApiResult.Failure(refusal.error)
        val latest = changes.groupBy { it.id }.values.map { versions -> versions.maxBy { it.version } }
        return ApiResult.Success(OrderQueue(latest.filter { it.isOpen }, changes.size.toString()))
    }

    override fun followChanges(storeId: String, cursor: String): Flow<OrderSignal> = flow {
        receive(cursor)
        val opened = situation.value
        if (opened.refusal == null && cursor.toInt() < oldestCursor) {
            emit(OrderSignal.Ended(ApiError.CURSOR_EXPIRED))
            return@flow
        }
        var sent = cursor.toInt()
        while (situation.value.refusal == null && situation.value.connection == opened.connection) {
            emit(OrderSignal.Alive)
            for (order in situation.value.changes.drop(sent)) emit(OrderSignal.Changed(OrderChange(order, (++sent).toString())))
            withTimeoutOrNull(3.seconds) {
                situation.first { it.changes.size > sent || it.refusal != null || it.connection != opened.connection }
            }
        }
        emit(situation.value.refusal ?: OrderSignal.Ended(ApiError.NETWORK))
    }

    fun receive(cursor: String?) {
        check(requests.size < 1_000) { "Too many requests" }
        requests += Request(clock.now(), cursor)
    }

    private fun change(update: (Situation) -> Situation) {
        situation.value = update(situation.value)
    }
}
