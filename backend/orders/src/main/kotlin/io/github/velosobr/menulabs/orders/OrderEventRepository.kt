package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.access.AccountNames
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.orders.OrderStep.PaymentStep
import io.github.velosobr.menulabs.orders.OrderStep.StatusStep
import io.github.velosobr.menulabs.shared.CancellationReason
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@Repository
class OrderEventRepository(private val jdbcClient: JdbcClient, private val accountNames: AccountNames) {

    /** Call it in the transaction that changes the order. `recorded` is how many events the order already has. */
    fun insertEvents(storeId: StoreId, orderId: UUID, events: List<OrderEvent>, recorded: Int = 0) {
        events.forEachIndexed { index, event -> insertEvent(storeId, orderId, recorded + index + 1, event) }
    }

    fun findEvents(storeId: StoreId, orderIds: Collection<UUID>): Map<UUID, List<OrderEvent>> {
        val events = jdbcClient.sql("SELECT * FROM orders.order_events WHERE store_id = :storeId AND order_id IN (:orderIds) ORDER BY position")
            .param("storeId", storeId.value)
            .param("orderIds", orderIds)
            .query { row, _ -> row.getObject("order_id", UUID::class.java) to row.toEvent() }
            .list()
        val names = accountNames.findNames(events.mapNotNull { (_, event) -> event.author.accountId }.toSet())
        return events.groupBy({ it.first }, { (_, event) -> event.copy(author = event.author.copy(name = names[event.author.accountId])) })
    }

    private fun insertEvent(storeId: StoreId, orderId: UUID, position: Int, event: OrderEvent) {
        val status = event.step as? StatusStep
        val payment = event.step as? PaymentStep
        jdbcClient.sql(
            """
            INSERT INTO orders.order_events (
                store_id, order_id, position, occurred_at, actor, account_id, from_status, to_status, from_payment, to_payment, reason, reason_text
            ) VALUES (
                :storeId, :orderId, :position, :occurredAt, :actor, :accountId, :fromStatus, :toStatus, :fromPayment, :toPayment, :reason, :reasonText
            )
            """,
        )
            .param("storeId", storeId.value)
            .param("orderId", orderId)
            .param("position", position)
            .param("occurredAt", event.at.atOffset(ZoneOffset.UTC))
            .param("actor", event.author.actor.name)
            .param("accountId", event.author.accountId)
            .param("fromStatus", status?.from?.name)
            .param("toStatus", status?.to?.name)
            .param("fromPayment", payment?.from?.name)
            .param("toPayment", payment?.to?.name)
            .param("reason", status?.cancellation?.reason?.name)
            .param("reasonText", status?.cancellation?.text)
            .update()
    }

    private fun ResultSet.toEvent() = OrderEvent(
        at = getObject("occurred_at", OffsetDateTime::class.java).toInstant(),
        author = OrderAuthor(OrderActor.valueOf(getString("actor")), getObject("account_id", UUID::class.java)),
        step = toStep(),
    )

    private fun ResultSet.toStep(): OrderStep {
        val status = getString("to_status") ?: return PaymentStep(
            from = PaymentStatus.valueOf(getString("from_payment")),
            to = PaymentStatus.valueOf(getString("to_payment")),
        )
        return StatusStep(
            from = getString("from_status")?.let(OrderStatus::valueOf),
            to = OrderStatus.valueOf(status),
            cancellation = getString("reason")?.let { Cancellation(CancellationReason.valueOf(it), getString("reason_text")) },
        )
    }
}
