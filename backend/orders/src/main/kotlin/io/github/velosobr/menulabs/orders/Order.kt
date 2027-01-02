package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import java.time.Instant
import java.util.UUID

data class Order(
    val id: UUID,
    val trackingCode: String,
    val number: Int,
    val version: Int,
    val source: OrderSource,
    val status: OrderStatus,
    val fulfillment: Fulfillment,
    val placedAt: Instant,
    val customer: Customer,
    val address: DeliveryAddress?,
    val items: List<OrderItem>,
    val currency: String,
    val subtotal: Money,
    val deliveryFee: Money,
    val total: Money,
    val payment: OrderPayment,
    val events: List<OrderEvent>,
) {
    val cancellation: Cancellation? get() = events.firstNotNullOfOrNull { (it.step as? OrderStep.StatusStep)?.cancellation }
}

enum class OrderSource { STOREFRONT, MANUAL }

data class Customer(val name: String, val phone: String?)

data class OrderItem(
    val productId: String,
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Money,
    val total: Money,
    val note: String?,
    val groups: List<OrderItemGroup>,
)

/** `includedQuantity` has the units that came free, and not the limit of the group. */
data class OrderItemGroup(val name: String, val includedQuantity: Int, val charge: Money, val options: List<OrderItemOption>)

data class OrderItemOption(val name: String, val quantity: Int, val price: Money)

data class DeliveryAddress(
    val street: String,
    val number: String,
    val complement: String?,
    val neighborhood: String?,
    val reference: String?,
)

data class OrderPayment(val method: PaymentMethod, val status: PaymentStatus, val changeFor: Money?)

/** What the customer sent. `notes` go by the position of the item. `registeredBy` is the account of a manual order. */
data class NewOrder(
    val draft: OrderDraft,
    val customer: Customer,
    val address: DeliveryAddress? = null,
    val notes: Map<Int, String> = emptyMap(),
    val registeredBy: UUID? = null,
) {
    val source: OrderSource get() = if (registeredBy == null) OrderSource.STOREFRONT else OrderSource.MANUAL
}
