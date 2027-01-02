package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult

private val lostAnswers = setOf(ApiError.NETWORK, ApiError.INVALID_RESPONSE, ApiError.SERVICE_UNAVAILABLE, ApiError.UNKNOWN)

sealed interface ChangeResult {
    data class Done(val order: Order) : ChangeResult
    data class NotDone(val order: Order) : ChangeResult

    /** @property order Null when it could not be read again. */
    data class ChangedElsewhere(val order: Order?) : ChangeResult
    data class Refused(val error: ApiError) : ChangeResult

    /** Nobody knows whether the change happened. */
    data object Unanswered : ChangeResult
}

/** Changes an order, and asks the server how it is before saying that the change failed. */
class OrderChanger(private val dataSource: OrderDataSource, private val storeId: String) {

    suspend fun change(request: ChangeRequest): ChangeResult = when (val answer = dataSource.changeOrder(storeId, request)) {
        is ApiResult.Success -> ChangeResult.Done(answer.value)
        is ApiResult.Failure -> when (answer.error) {
            ApiError.ORDER_CONFLICT -> readAgain(request, otherwise = { ChangeResult.ChangedElsewhere(it) }) ?: ChangeResult.ChangedElsewhere(null)
            in lostAnswers -> readAgain(request, otherwise = { ChangeResult.NotDone(it) }) ?: ChangeResult.Unanswered
            else -> ChangeResult.Refused(answer.error)
        }
    }

    private suspend fun readAgain(request: ChangeRequest, otherwise: (Order) -> ChangeResult): ChangeResult? {
        val order = (dataSource.getOrder(storeId, request.orderId) as? ApiResult.Success)?.value ?: return null
        return if (request.action.isDone(order)) ChangeResult.Done(order) else otherwise(order)
    }
}
