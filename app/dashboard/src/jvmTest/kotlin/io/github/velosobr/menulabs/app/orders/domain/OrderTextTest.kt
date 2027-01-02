package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.orders.itemOf
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OrderTextTest {

    @Test
    fun `an order as text says nothing about the people and the place`() {
        val order = orderOf(7).copy(
            customer = Customer("Marina Souza", "+5516991234567"),
            address = Address("Rua das Acácias", "120", "Apto 32", "Jardim América", "Portão azul"),
            items = listOf(itemOf("X-salada").copy(note = "Tocar o interfone")),
            cancellation = Cancellation(CancellationReason.OTHER, "Cliente mudou"),
            events = listOf(OrderEvent(openingTime, "Beatriz", OrderStatus.ACCEPTED, paymentStatus = null)),
        )
        val texts = listOf(order, OrderQueue(listOf(order), "1"), OrderSignal.Changed(OrderChange(order, "1")), OrderFeedState.Following(listOf(order), null), ChangeRequest("order-7", 7, OrderAction.CANCEL, order.cancellation)).map { it.toString() }

        for (secret in listOf("Marina", "99123", "Acácias", "120", "Apto", "América", "azul", "interfone", "mudou", "Beatriz")) {
            assertEquals(emptyList<String>(), texts.filter { secret in it }) { secret }
        }
        assertTrue(texts.all { "order-7" in it })
    }
}
