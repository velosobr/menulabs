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
import io.github.velosobr.menulabs.app.orders.data.dto.OrderQueueDto
import io.github.velosobr.menulabs.app.orders.data.mapper.toDomain
import io.github.velosobr.menulabs.app.orders.domain.OrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderSignal
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.retry
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.HttpHeaders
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

private const val ORDER_CHANGE = "order-change"
private val longestSilence = 10.seconds

private class StreamRefusedException(val error: ApiError, val retryAfter: Duration) : Exception()

internal class KtorOrderDataSource(private val client: HttpClient) : OrderDataSource {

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
