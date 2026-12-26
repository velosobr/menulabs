package io.github.velosobr.menulabs.shared

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class OrderPricingTest {

    private val water = Product(id = "water", name = "Água", available = true, price = Money(400), groups = emptyList())
    private val settings = OrderSettings(
        delivery = DeliveryPricing.Fixed(Money(500)),
        pickupEnabled = false,
        minimumOrder = Money.ZERO,
        paymentMethods = setOf(PaymentMethod.CASH),
    )

    @Test
    fun `a preview does not need the total the customer saw`() {
        val result = priceOrder(draft(), settings, mapOf(water.id to water)) as Validated.Valid

        assertEquals(Money(1300), result.value.total)
    }

    @Test
    fun `problems in the items, fulfillment and payment are returned together`() {
        val draft = draft(productId = "unknown", fulfillment = Fulfillment.PICKUP, payment = PaymentChoice(PaymentMethod.PIX))

        val result = priceOrder(draft, settings, emptyMap()) as Validated.Invalid

        assertEquals(setOf("items[0].productId", "fulfillment", "payment.method"), result.errors.map { it.path }.toSet())
    }

    @Test
    fun `fees stay within the price limits`() {
        assertThrows(IllegalArgumentException::class.java) { DeliveryPricing.Fixed(Money(-1)) }
        assertThrows(IllegalArgumentException::class.java) { DeliveryArea("downtown", "Centro", Money(-1)) }
    }

    private fun draft(
        productId: String = water.id,
        fulfillment: Fulfillment = Fulfillment.DELIVERY,
        payment: PaymentChoice = PaymentChoice(PaymentMethod.CASH),
    ) = OrderDraft(
        items = listOf(OrderDraftItem(productId, ProductSelection(), quantity = 2)),
        fulfillment = fulfillment,
        payment = payment,
    )
}
