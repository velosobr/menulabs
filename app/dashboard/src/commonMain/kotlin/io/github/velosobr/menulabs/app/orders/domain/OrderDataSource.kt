package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow

interface OrderDataSource {
    suspend fun getOrder(storeId: String, orderId: String): ApiResult<Order>
    suspend fun changeOrder(storeId: String, request: ChangeRequest): ApiResult<Order>
    suspend fun getQueue(storeId: String): ApiResult<OrderQueue>
    fun followChanges(storeId: String, cursor: String): Flow<OrderSignal>
}

sealed interface OrderSignal {
    data object Alive : OrderSignal
    data class Changed(val change: OrderChange) : OrderSignal
    data class RetryTime(val wait: Duration) : OrderSignal
    data class Ended(val error: ApiError, val retryAfter: Duration = Duration.ZERO) : OrderSignal
}
