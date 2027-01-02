package io.github.velosobr.menulabs.app.orders.domain

import androidx.compose.runtime.getValue
import io.github.velosobr.menulabs.app.apiContract
import io.github.velosobr.menulabs.app.orders.dueRefund
import io.github.velosobr.menulabs.app.orders.nextStatusesOf
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.paidPix
import io.github.velosobr.menulabs.app.orders.pendingCash
import io.github.velosobr.menulabs.app.orders.pendingPix
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.Test

class OrderActionTest {

    private class Example(val order: Order, val next: List<String>)

    private val examples: List<Example> = casesOf("order-next-states").flatMap { (input, expected) ->
        val status = OrderStatus.valueOf(input.text("from"))
        val next = expected.list("nextStates")
        PaymentMethod.entries.flatMap { method ->
            casesOf("payment-next-states").filter { (input, _) -> input.text("orderStatus") == status.name }.map { (input, expected) ->
                val payment = Payment(
                    method = method,
                    status = PaymentStatus.valueOf(input.text("from")),
                    nextStatuses = expected.list("nextStates").map(PaymentStatus::valueOf),
                    changeFor = null,
                    isRefundDue = expected.text("refundDue").toBoolean(),
                )
                Example(orderOf(1, payment = payment).copy(status = status, nextStatuses = next.map(OrderStatus::valueOf)), next)
            }
        }
    }

    @Test
    fun `offers the next step of every state`() {
        val cash = orderOf(1)
        val pix = orderOf(1, payment = pendingPix)
        val paid = orderOf(1, payment = paidPix)
        val expected = listOf(
            pix to OrderAction.ACCEPT,
            pix.at(OrderStatus.ACCEPTED) to OrderAction.CONFIRM_PIX,
            paid.at(OrderStatus.ACCEPTED) to OrderAction.PREPARE,
            cash.at(OrderStatus.ACCEPTED) to OrderAction.PREPARE,
            cash.at(OrderStatus.PREPARING) to OrderAction.MARK_READY,
            cash.at(OrderStatus.READY, Fulfillment.DELIVERY) to OrderAction.SEND_OUT,
            cash.at(OrderStatus.READY) to OrderAction.RECEIVE_AND_COMPLETE,
            cash.at(OrderStatus.OUT_FOR_DELIVERY) to OrderAction.RECEIVE_AND_COMPLETE,
            paid.at(OrderStatus.READY) to OrderAction.COMPLETE,
            paid.at(OrderStatus.OUT_FOR_DELIVERY) to OrderAction.COMPLETE,
            cash.at(OrderStatus.COMPLETED) to null,
            cash.at(OrderStatus.REJECTED) to null,
            cash.at(OrderStatus.CANCELLED) to null,
            orderOf(1, status = OrderStatus.CANCELLED, payment = dueRefund) to OrderAction.MARK_REFUNDED,
        )

        assertEquals(expected.map { it.second }, expected.map { (order, _) -> order.nextAction })
    }

    @Test
    fun `never offers what the rules refuse`() {
        assertEquals(casesOf("order-next-states").size * PaymentMethod.entries.size * 3, examples.size)
        for (example in examples) {
            val order = example.order
            val target = when (order.nextAction) {
                OrderAction.ACCEPT -> "ACCEPTED"
                OrderAction.PREPARE -> "PREPARING"
                OrderAction.MARK_READY -> "READY"
                OrderAction.SEND_OUT -> "OUT_FOR_DELIVERY"
                OrderAction.RECEIVE_AND_COMPLETE, OrderAction.COMPLETE -> "COMPLETED"
                OrderAction.REJECT, OrderAction.CANCEL -> fail("$order")
                OrderAction.CONFIRM_PIX, OrderAction.MARK_REFUNDED, null -> null
            }
            assertTrue(target == null || target in example.next) { "$order" }
            val needsPix = order.payment.method == PaymentMethod.PIX && (target == "PREPARING" || target == "COMPLETED")
            assertTrue(!needsPix || order.payment.status == PaymentStatus.CONFIRMED) { "$order" }
            if (order.nextAction == OrderAction.CONFIRM_PIX) assertTrue(PaymentStatus.CONFIRMED in order.payment.nextStatuses) { "$order" }
            if (order.nextAction == OrderAction.MARK_REFUNDED) assertTrue(PaymentStatus.REFUNDED in order.payment.nextStatuses) { "$order" }
        }
    }

    @Test
    fun `rejects only what was not accepted, and cancels only what goes on`() {
        for (example in examples) {
            val expected = when {
                "REJECTED" in example.next -> OrderAction.REJECT
                "CANCELLED" in example.next -> OrderAction.CANCEL
                else -> null
            }
            assertEquals(expected, example.order.wayOut) { "${example.order}" }
        }
        assertNull(orderOf(1, status = OrderStatus.UNKNOWN).copy(nextStatuses = listOf(OrderStatus.CANCELLED)).wayOut)
    }

    @Test
    fun `asks for a newer app only when the order waits for something unknown`() {
        val known = examples.map { it.order }.filter { it.payment.method != PaymentMethod.UNKNOWN && it.payment.status != PaymentStatus.REFUNDED }
        assertEquals(emptyList<Order>(), known.filter { it.needsNewerApp })
        assertTrue(orderOf(1, status = OrderStatus.UNKNOWN).needsNewerApp)
        assertTrue(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingCash.copy(method = PaymentMethod.UNKNOWN)).needsNewerApp)
    }

    @Test
    fun `offers only the reasons that make sense`() {
        val pickup = orderOf(1)
        val pix = orderOf(1, payment = pendingPix).copy(fulfillment = Fulfillment.DELIVERY)
        val extra = setOf(CancellationReason.OUT_OF_DELIVERY_AREA, CancellationReason.NOT_PAID)

        assertEquals(emptySet<CancellationReason>(), pickup.reasonsTo(OrderAction.REJECT).intersect(extra))
        assertEquals(extra, pix.reasonsTo(OrderAction.REJECT).intersect(extra))
        assertEquals(setOf(CancellationReason.NOT_PAID), pix.reasonsTo(OrderAction.CANCEL).intersect(extra))
        assertFalse(CancellationReason.UNKNOWN in pix.reasonsTo(OrderAction.REJECT))
    }

    @Test
    fun `offers nothing that the server does not allow`() {
        assertNull(orderOf(1).copy(nextStatuses = listOf(OrderStatus.REJECTED)).nextAction)
        assertNull(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix.copy(nextStatuses = emptyList())).nextAction)
        assertNull(orderOf(1, status = OrderStatus.CANCELLED, payment = dueRefund.copy(nextStatuses = emptyList())).nextAction)
    }

    @Test
    fun `offers nothing for a state or a payment that it does not know`() {
        assertNull(orderOf(1, status = OrderStatus.UNKNOWN).copy(nextStatuses = listOf(OrderStatus.READY)).nextAction)
        assertNull(orderOf(1, status = OrderStatus.ACCEPTED).copy(nextStatuses = listOf(OrderStatus.UNKNOWN, OrderStatus.CANCELLED)).nextAction)
        val voucher = pendingCash.copy(method = PaymentMethod.UNKNOWN)
        assertNull(orderOf(1, status = OrderStatus.ACCEPTED, payment = voucher).nextAction)
        assertNull(orderOf(1, status = OrderStatus.READY, payment = voucher).nextAction)
        assertEquals(OrderAction.MARK_READY, orderOf(1, status = OrderStatus.PREPARING, payment = voucher).nextAction)
    }

    private fun Order.at(status: OrderStatus, fulfillment: Fulfillment = Fulfillment.PICKUP) =
        copy(status = status, fulfillment = fulfillment, nextStatuses = nextStatusesOf(status, fulfillment))

    private fun casesOf(file: String): List<Pair<JsonObject, JsonObject>> =
        Json.parseToJsonElement(apiContract.resolveSibling("domain-examples/$file.json").readText()).jsonObject.getValue("cases").jsonArray
            .map { it.jsonObject.getValue("input").jsonObject to it.jsonObject.getValue("expected").jsonObject }

    private fun JsonObject.text(name: String) = getValue(name).jsonPrimitive.content

    private fun JsonObject.list(name: String) = getValue(name).jsonArray.map { it.jsonPrimitive.content }
}
