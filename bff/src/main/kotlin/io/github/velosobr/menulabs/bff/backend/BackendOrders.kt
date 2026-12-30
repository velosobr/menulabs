package io.github.velosobr.menulabs.bff.backend

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.service.annotation.PostExchange
import java.time.Instant
import java.util.UUID

interface BackendOrderApi {

    @PostExchange("/stores/{storeId}/orders")
    fun placeOrder(
        @PathVariable storeId: String,
        @RequestHeader("Idempotency-Key") idempotencyKey: UUID,
        @RequestBody order: BackendPlaceOrderRequest,
    ): BackendOrder
}

data class BackendPlaceOrderRequest(
    val items: List<BackendItemRequest>,
    val fulfillment: String,
    val payment: PaymentChoice,
    val expectedTotal: Long,
    val customer: Customer,
)

data class BackendItemRequest(val productId: String, val quantity: Int)

data class PaymentChoice(val method: String, val changeFor: Long?)

data class Customer(val name: String, val phone: String)

data class BackendOrder(
    val id: String,
    val version: Int,
    val number: Int,
    val status: String,
    val fulfillment: String,
    val placedAt: Instant,
    val customer: Customer,
    val items: List<BackendOrderItem>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: BackendPayment,
)

data class BackendOrderItem(val productName: String, val quantity: Int, val unitPrice: Long, val total: Long)

data class BackendPayment(val method: String, val status: String, val changeFor: Long?)
