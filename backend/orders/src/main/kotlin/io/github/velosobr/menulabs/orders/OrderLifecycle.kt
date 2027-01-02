package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.api.ruleViolation
import io.github.velosobr.menulabs.common.api.toApiErrors
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.orders.OrderStep.PaymentStep
import io.github.velosobr.menulabs.orders.OrderStep.StatusStep
import io.github.velosobr.menulabs.shared.DomainError
import io.github.velosobr.menulabs.shared.DomainErrorCode
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.OrderStatusChange
import io.github.velosobr.menulabs.shared.PaymentStatus
import io.github.velosobr.menulabs.shared.PaymentTiming
import io.github.velosobr.menulabs.shared.StatusChangeResult
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.checkOrderStatusChange
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/** What a member of the store asked for. `receivesPayment` is for cash and card, received with the conclusion. */
data class WantedStatus(val status: OrderStatus, val cancellation: Cancellation?, val receivesPayment: Boolean)

@Service
class OrderLifecycle(
    private val storeTransactions: StoreTransactions,
    private val orderRepository: OrderRepository,
    private val orderEventRepository: OrderEventRepository,
    private val orderChangeRepository: OrderChangeRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun findOrder(storeId: StoreId, orderId: UUID): Order =
        storeTransactions.inStore(storeId) { orderRepository.findOrders(storeId, setOf(orderId)).singleOrNull() }
            ?: throw ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")

    /** Asking for the current status returns the order as it is, and records nothing. */
    fun changeStatus(storeId: StoreId, orderId: UUID, wanted: WantedStatus, accountId: UUID): Order = storeTransactions.inStore(storeId) {
        orderRepository.lockOrder(storeId, orderId)
        val order = findOrder(storeId, orderId)
        val steps = order.stepsTo(wanted)
        if (steps.isEmpty()) order else saveSteps(storeId, order, steps, accountId)
    }

    private fun saveSteps(storeId: StoreId, order: Order, steps: List<OrderStep>, accountId: UUID): Order {
        val now = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        orderRepository.updateStatuses(
            storeId,
            order.id,
            status = steps.firstNotNullOfOrNull { (it as? StatusStep)?.to } ?: order.status,
            paymentStatus = steps.firstNotNullOfOrNull { (it as? PaymentStep)?.to } ?: order.payment.status,
        )
        orderEventRepository.insertEvents(storeId, order.id, steps.map { OrderEvent(now, OrderAuthor.member(accountId), it) }, recorded = order.events.size)
        orderChangeRepository.insertChange(storeId, order.id)
        eventPublisher.publishEvent(OrderChanged(storeId))
        return findOrder(storeId, order.id)
    }

    private fun Order.stepsTo(wanted: WantedStatus): List<OrderStep> {
        val receivesNow = wanted.receivesPayment && payment.status == PaymentStatus.PENDING && payment.method.timing == PaymentTiming.ON_HANDOVER
        val change = OrderStatusChange(
            from = status,
            to = wanted.status,
            fulfillment = fulfillment,
            paymentTiming = payment.method.timing,
            paymentStatus = if (receivesNow) PaymentStatus.CONFIRMED else payment.status,
            reason = wanted.cancellation?.reason,
            reasonText = wanted.cancellation?.text,
        )
        return when (val result = checkOrderStatusChange(change)) {
            is Validated.Invalid -> throw refusalOf(result.errors)
            is Validated.Valid -> when (result.value) {
                StatusChangeResult.UNCHANGED -> emptyList()
                StatusChangeResult.CHANGED -> listOfNotNull(
                    PaymentStep(payment.status, PaymentStatus.CONFIRMED).takeIf { receivesNow },
                    StatusStep(status, wanted.status, wanted.cancellation.takeIf { wanted.status.endsWithReason }),
                )
            }
        }
    }

    private val OrderStatus.endsWithReason: Boolean get() = this == OrderStatus.REJECTED || this == OrderStatus.CANCELLED

    private fun refusalOf(errors: List<DomainError>): ProblemException =
        if (errors.any { it.code == DomainErrorCode.REASON_REQUIRED }) {
            ruleViolation(errors.toApiErrors())
        } else {
            ProblemException(HttpStatus.CONFLICT, "ORDER_CONFLICT", errors.map { ApiError(it.code.name, requestPathOf(it.code)) })
        }

    private fun requestPathOf(code: DomainErrorCode): String? = "status".takeIf { code == DomainErrorCode.INVALID_ORDER_TRANSITION }
}
