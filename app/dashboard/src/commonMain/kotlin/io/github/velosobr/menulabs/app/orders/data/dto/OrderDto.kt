package io.github.velosobr.menulabs.app.orders.data.dto

import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
internal data class OrderQueueDto(val orders: List<OrderDto>, val cursor: String)

@Serializable
internal data class OrderChangeDto(val cursor: String, val order: OrderDto)

@Serializable
internal data class OrderDto(
    val id: String,
    val version: Long,
    val number: Int,
    val source: String,
    val status: String,
    val nextStatuses: List<String>,
    val cancellation: CancellationDto?,
    val fulfillment: String,
    val placedAt: Instant,
    val customer: CustomerDto?,
    val address: AddressDto?,
    val items: List<OrderItemDto>,
    val currency: String,
    val subtotal: Long,
    val deliveryFee: Long,
    val total: Long,
    val payment: OrderPaymentDto,
    val trackingUrl: String,
    val events: List<OrderEventDto>,
)

@Serializable
internal data class CancellationDto(val reason: String, val text: String?)

@Serializable
internal data class CustomerDto(val name: String, val phone: String? = null)

@Serializable
internal data class AddressDto(
    val street: String,
    val number: String,
    val complement: String? = null,
    val neighborhood: String? = null,
    val reference: String? = null,
)

@Serializable
internal data class OrderItemDto(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val total: Long,
    val note: String?,
    val groups: List<OrderItemGroupDto>,
)

@Serializable
internal data class OrderItemGroupDto(val options: List<OrderItemOptionDto>)

@Serializable
internal data class OrderItemOptionDto(val name: String, val quantity: Int)

@Serializable
internal data class OrderPaymentDto(val method: String, val status: String, val nextStatuses: List<String>, val changeFor: Long?, val refundDue: Boolean)

@Serializable
internal data class OrderEventDto(val at: Instant, val actor: String?, val orderStatus: String?, val paymentStatus: String?)
