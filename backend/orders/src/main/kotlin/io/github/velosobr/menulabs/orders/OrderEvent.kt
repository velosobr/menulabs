package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.CancellationReason
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentStatus
import java.time.Instant
import java.util.UUID

data class OrderEvent(val at: Instant, val author: OrderAuthor, val step: OrderStep)

/** `UNKNOWN` is for the orders that the store registered before the record existed. */
enum class OrderActor { CUSTOMER, MEMBER, UNKNOWN }

/** A member without a name had the account deleted. */
data class OrderAuthor(val actor: OrderActor, val accountId: UUID?, val name: String? = null) {

    companion object {
        val CUSTOMER = OrderAuthor(OrderActor.CUSTOMER, accountId = null)

        fun member(accountId: UUID) = OrderAuthor(OrderActor.MEMBER, accountId)
    }
}

sealed interface OrderStep {

    data class StatusStep(val from: OrderStatus?, val to: OrderStatus, val cancellation: Cancellation? = null) : OrderStep

    data class PaymentStep(val from: PaymentStatus, val to: PaymentStatus) : OrderStep
}

/** Only the members of the store read `text`, which may have personal data. */
data class Cancellation(val reason: CancellationReason, val text: String?)
