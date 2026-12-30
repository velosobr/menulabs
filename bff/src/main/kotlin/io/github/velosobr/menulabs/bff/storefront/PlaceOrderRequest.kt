package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.backend.BackendItemRequest
import io.github.velosobr.menulabs.bff.backend.BackendPlaceOrderRequest
import io.github.velosobr.menulabs.bff.backend.Customer
import io.github.velosobr.menulabs.bff.backend.PaymentChoice

data class PlaceOrderRequest(
    val items: List<OrderItemRequest>,
    val fulfillment: String,
    val payment: PaymentChoice,
    val expectedTotal: Long,
    val customer: Customer,
)

data class OrderItemRequest(
    val productId: String,
    val variantId: String?,
    val options: List<SelectedOption>,
    val quantity: Int,
    val note: String?,
)

data class SelectedOption(val groupId: String, val optionId: String, val quantity: Int)

// TODO(be-orders): remove when the backend saves these fields.
internal fun PlaceOrderRequest.unsupportedFields(): List<String> = items.flatMapIndexed { index, item ->
    listOfNotNull(
        "variantId".takeIf { item.variantId != null },
        "options".takeIf { item.options.isNotEmpty() },
        "note".takeIf { !item.note.isNullOrBlank() },
    ).map { "items[$index].$it" }
}

internal fun PlaceOrderRequest.toBackendRequest() = BackendPlaceOrderRequest(
    items = items.map { BackendItemRequest(it.productId, it.quantity) },
    fulfillment = fulfillment,
    payment = payment,
    expectedTotal = expectedTotal,
    customer = customer,
)
