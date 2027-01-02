package io.github.velosobr.menulabs.bff.backend

import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange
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

    @GetExchange("/stores/{storeId}/queue")
    fun getQueue(@RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String, @PathVariable storeId: String): BackendQueue

    @GetExchange("/stores/{storeId}/order-changes")
    fun getChanges(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
        @PathVariable storeId: String,
        @RequestParam after: String,
    ): BackendChanges
}

data class BackendPlaceOrderRequest(
    val items: List<BackendItemRequest>,
    val fulfillment: String,
    val neighborhoodId: String?,
    val address: DeliveryAddress?,
    val payment: PaymentChoice,
    val expectedTotal: Long,
    val customer: Customer,
)

data class BackendItemRequest(
    val productId: String,
    val variantId: String?,
    val options: List<SelectedOption>,
    val quantity: Int,
    val note: String?,
)

data class SelectedOption(val groupId: String, val optionId: String, val quantity: Int)

data class DeliveryAddress(
    val street: String,
    val number: String,
    val complement: String?,
    val neighborhood: String?,
    val reference: String?,
)

data class PaymentChoice(val method: String, val changeFor: Long?)

data class Customer(val name: String, val phone: String)

/** Without a phone when the store registered the order. */
data class OrderCustomer(val name: String, val phone: String?)

data class BackendOrder(
    val id: String,
    val trackingCode: String,
    val version: Int,
    val number: Int,
    val source: String,
    val status: String,
    val nextStatuses: List<String>,
    val fulfillment: String,
    val placedAt: Instant,
    val customer: OrderCustomer,
    val address: DeliveryAddress?,
    val items: List<BackendOrderItem>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: BackendPayment,
    val cancellation: OrderCancellation? = null,
    val events: List<BackendOrderEvent> = emptyList(),
)

/** `text` was written by the store, and only its members read it. */
data class OrderCancellation(val reason: String, val text: String?)

/** `actorName` is missing for the customer, and when the person is not known anymore. */
data class BackendOrderEvent(val at: Instant, val actorName: String?, val orderStatus: String?, val paymentStatus: String?)

data class BackendOrderItem(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Long,
    val total: Long,
    val note: String?,
    val groups: List<OrderItemGroup>,
)

data class OrderItemGroup(val name: String, val includedQuantity: Int, val charge: Long, val options: List<OrderItemOption>)

data class OrderItemOption(val name: String, val quantity: Int, val price: Long)

data class BackendPayment(
    val method: String,
    val status: String,
    val nextStatuses: List<String>,
    val changeFor: Long?,
    val refundDue: Boolean,
)

data class BackendQueue(val orders: List<BackendOrder>, val cursor: String)

data class BackendChanges(val changes: List<BackendChange>, val hasMore: Boolean)

data class BackendChange(val cursor: String, val order: BackendOrder)
