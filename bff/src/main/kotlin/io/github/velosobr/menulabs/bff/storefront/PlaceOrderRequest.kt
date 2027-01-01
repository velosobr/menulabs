package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.backend.BackendItemRequest
import io.github.velosobr.menulabs.bff.backend.BackendPlaceOrderRequest
import io.github.velosobr.menulabs.bff.backend.Customer
import io.github.velosobr.menulabs.bff.backend.DeliveryAddress
import io.github.velosobr.menulabs.bff.backend.PaymentChoice
import io.github.velosobr.menulabs.bff.backend.SelectedOption

data class PlaceOrderRequest(
    val items: List<OrderItemRequest>,
    val fulfillment: String,
    val neighborhoodId: String?,
    val address: DeliveryAddress?,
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

internal fun PlaceOrderRequest.toBackendRequest() = BackendPlaceOrderRequest(
    items = items.map { BackendItemRequest(it.productId, it.variantId, it.options, it.quantity, it.note) },
    fulfillment = fulfillment,
    neighborhoodId = neighborhoodId,
    address = address,
    payment = payment,
    expectedTotal = expectedTotal,
    customer = customer,
)
