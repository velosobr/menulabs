package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.shared.CancellationReason
import io.github.velosobr.menulabs.shared.OrderStatus
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus

// Not a data class: its text would show the written reason.
class UpdateOrderStatusRequest(
    val status: OrderStatus,
    val reason: CancellationReason?,
    @field:Size(max = 200) val reasonText: String?,
    val confirmPayment: Boolean = false,
)

internal fun UpdateOrderStatusRequest.toWantedStatus(): WantedStatus {
    if (confirmPayment && status != OrderStatus.COMPLETED) {
        throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", listOf(ApiError("INVALID_FIELD", "confirmPayment")))
    }
    return WantedStatus(status, reason?.let { Cancellation(it, reasonText.trimToNull()) }, receivesPayment = confirmPayment)
}
