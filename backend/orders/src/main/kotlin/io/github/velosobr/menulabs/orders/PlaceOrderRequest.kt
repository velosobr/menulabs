package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderDraftItem
import io.github.velosobr.menulabs.shared.PaymentChoice
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.ProductSelection
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class PlaceOrderRequest(
    val items: List<OrderItemRequest>,
    val fulfillment: Fulfillment,
    val payment: PaymentRequest,
    val expectedTotal: Long,
    @field:Valid val customer: CustomerRequest,
)

data class OrderItemRequest(val productId: String, val quantity: Int)

data class PaymentRequest(val method: PaymentMethod, val changeFor: Long?)

data class CustomerRequest(
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:Pattern(regexp = """^\+[1-9][0-9]{7,14}$""") val phone: String,
)

internal fun PlaceOrderRequest.toDraft() = OrderDraft(
    items = items.map { OrderDraftItem(it.productId, ProductSelection(), it.quantity) },
    fulfillment = fulfillment,
    payment = PaymentChoice(payment.method, payment.changeFor?.let(::Money)),
    expectedTotal = Money(expectedTotal),
)

internal fun CustomerRequest.toCustomer() = Customer(name, phone)
