package io.github.velosobr.menulabs.app.orders.data

import io.github.velosobr.menulabs.app.core.data.ServerSentEvent
import io.github.velosobr.menulabs.app.core.data.ServerSentEventParser
import io.github.velosobr.menulabs.app.core.data.apiErrorOf
import io.github.velosobr.menulabs.app.core.data.apiJson
import io.github.velosobr.menulabs.app.core.data.requestJson
import io.github.velosobr.menulabs.app.core.data.retryAfter
import io.github.velosobr.menulabs.app.core.data.session.NoAccessException
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.map
import io.github.velosobr.menulabs.app.orders.data.dto.OrderChangeDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderDto
import io.github.velosobr.menulabs.app.orders.data.dto.OrderQueueDto
import io.github.velosobr.menulabs.app.orders.data.dto.UpdateOrderStatusDto
import io.github.velosobr.menulabs.app.orders.data.dto.UpdatePaymentStatusDto
import io.github.velosobr.menulabs.app.orders.data.mapper.toDomain
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderSignal
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.retry
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import io.ktor.utils.io.readLine
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.timeout
import kotlinx.coroutines.flow.transform
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val ORDER_CHANGE = "order-change"
private val longestSilence = 10.seconds

private class StreamRefusedException(val error: ApiError, val retryAfter: Duration) : Exception()

internal class KtorOrderDataSource(private val client: HttpClient) : OrderDataSource {

    override suspend fun getOrder(storeId: String, orderId: String): ApiResult<Order> =
        client.requestJson<OrderDto>("stores/$storeId/orders/$orderId").map { it.toDomain() }

    override suspend fun changeOrder(storeId: String, request: ChangeRequest): ApiResult<Order> {
        val order = "stores/$storeId/orders/${request.orderId}"
        val answer = when (request.action) {
            OrderAction.ACCEPT -> changeStatus(order, UpdateOrderStatusDto("ACCEPTED"))
            OrderAction.PREPARE -> changeStatus(order, UpdateOrderStatusDto("PREPARING"))
            OrderAction.MARK_READY -> changeStatus(order, UpdateOrderStatusDto("READY"))
            OrderAction.SEND_OUT -> changeStatus(order, UpdateOrderStatusDto("OUT_FOR_DELIVERY"))
            OrderAction.RECEIVE_AND_COMPLETE -> changeStatus(order, UpdateOrderStatusDto("COMPLETED", confirmPayment = true))
            OrderAction.COMPLETE -> changeStatus(order, UpdateOrderStatusDto("COMPLETED"))
            OrderAction.REJECT -> changeStatus(order, UpdateOrderStatusDto("REJECTED", request.cancellation?.reason?.name, request.cancellation?.text))
            OrderAction.CANCEL -> changeStatus(order, UpdateOrderStatusDto("CANCELLED", request.cancellation?.reason?.name, request.cancellation?.text))
            OrderAction.CONFIRM_PIX -> changePayment(order, UpdatePaymentStatusDto("CONFIRMED"))
            OrderAction.MARK_REFUNDED -> changePayment(order, UpdatePaymentStatusDto("REFUNDED"))
        }
        return answer.map { it.toDomain() }
    }

    private suspend fun changeStatus(order: String, change: UpdateOrderStatusDto): ApiResult<OrderDto> = client.requestJson("$order/status") { put(change) }

    private suspend fun changePayment(order: String, change: UpdatePaymentStatusDto): ApiResult<OrderDto> =
        client.requestJson("$order/payment-status") { put(change) }

    private inline fun <reified T> HttpRequestBuilder.put(body: T) {
        method = HttpMethod.Put
        setBody(TextContent(apiJson.encodeToString(body), ContentType.Application.Json))
    }

    override suspend fun getQueue(storeId: String): ApiResult<OrderQueue> =
        client.requestJson<OrderQueueDto>("stores/$storeId/queue").map { it.toDomain() }

    @OptIn(FlowPreview::class)
    override fun followChanges(storeId: String, cursor: String): Flow<OrderSignal> = flow {
        val parser = ServerSentEventParser()
        streamLines(storeId, cursor).timeout(longestSilence)
            .transform { line -> parser.read(line)?.toSignal()?.let { emit(it) } }
            .collect { emit(it) }
        emit(OrderSignal.Ended(ApiError.NETWORK))
    }.catch { emit(it.toEnd()) }

    private fun streamLines(storeId: String, cursor: String): Flow<String> = flow {
        val request = client.prepareGet("stores/$storeId/order-changes/stream") {
            header(HttpHeaders.Accept, "text/event-stream")
            header("Last-Event-ID", cursor)
            timeout { requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS }
            retry { noRetry() }
        }
        request.execute { response ->
            if (!response.status.isSuccess()) {
                throw StreamRefusedException(apiErrorOf(response.status, response.bodyAsText()), response.retryAfter() ?: Duration.ZERO)
            }
            val body = response.bodyAsChannel()
            while (true) emit(body.readLine() ?: break)
        }
    }

    private fun ServerSentEvent.toSignal(): OrderSignal? = when (this) {
        is ServerSentEvent.Comment -> OrderSignal.Alive
        is ServerSentEvent.RetryTime -> OrderSignal.RetryTime(wait)
        is ServerSentEvent.Message ->
            if (event == ORDER_CHANGE) OrderSignal.Changed(apiJson.decodeFromString<OrderChangeDto>(data).toDomain()) else null
    }

    private fun Throwable.toEnd(): OrderSignal.Ended = when (val cause = unwrapCancellationException()) {
        is NoAccessException -> OrderSignal.Ended(cause.failure.error, cause.failure.retryAfter ?: Duration.ZERO)
        is StreamRefusedException -> OrderSignal.Ended(cause.error, cause.retryAfter)
        is SerializationException -> OrderSignal.Ended(ApiError.INVALID_RESPONSE)
        is TimeoutCancellationException, is IOException -> OrderSignal.Ended(ApiError.NETWORK)
        else -> throw cause
    }
}
