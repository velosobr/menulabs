package io.github.velosobr.menulabs.shared

public enum class Fulfillment { DELIVERY, PICKUP }

public sealed interface DeliveryPricing {

    public data class Fixed(val fee: Money) : DeliveryPricing {
        init {
            requirePrice(fee)
        }
    }

    public data class ByNeighborhood(val areas: List<DeliveryArea>) : DeliveryPricing
}

public data class DeliveryArea(val id: String, val name: String, val fee: Money) {
    init {
        requirePrice(fee)
    }
}

public data class OrderSettings(
    val delivery: DeliveryPricing?,
    val pickupEnabled: Boolean,
    val minimumOrder: Money,
    val paymentMethods: Set<PaymentMethod>,
)

public data class OrderDraft(
    val items: List<OrderDraftItem>,
    val fulfillment: Fulfillment,
    val neighborhoodId: String? = null,
    val payment: PaymentChoice,
    val expectedTotal: Money? = null,
)

public data class OrderDraftItem(val productId: String, val selection: ProductSelection, val quantity: Int)

public data class PaymentChoice(val method: PaymentMethod, val changeFor: Money? = null)

public data class OrderPrice(
    val items: List<OrderItemPrice>,
    val subtotal: Money,
    val deliveryFee: Money,
    val total: Money,
    val change: Money?,
)

public data class OrderItemPrice(val unitPrice: Money, val groupCharges: Map<String, Money>, val total: Money)

public object OrderLimits {
    public const val MAX_ITEMS: Int = 50
    public const val MAX_QUANTITY: Int = 50
}
