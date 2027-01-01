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
    val status: String,
    val nextStatuses: List<String>,
    val fulfillment: String,
    val placedAt: Instant,
    val customer: CustomerDto?,
    val address: AddressDto?,
    val items: List<OrderItemDto>,
    val currency: String,
    val total: Long,
    val payment: OrderPaymentDto,
)

@Serializable
internal data class CustomerDto(val name: String)

@Serializable
internal data class AddressDto(val neighborhood: String)

@Serializable
internal data class OrderItemDto(val productName: String, val quantity: Int)

@Serializable
internal data class OrderPaymentDto(val method: String, val status: String, val changeFor: Long?, val refundDue: Boolean)
