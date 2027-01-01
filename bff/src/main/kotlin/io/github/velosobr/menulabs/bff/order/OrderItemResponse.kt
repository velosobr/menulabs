package io.github.velosobr.menulabs.bff.order

import io.github.velosobr.menulabs.bff.backend.BackendOrderItem
import io.github.velosobr.menulabs.bff.backend.OrderItemGroup

data class OrderItemResponse(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Long,
    val total: Long,
    val note: String?,
    val groups: List<OrderItemGroup>,
)

fun BackendOrderItem.toResponse() = OrderItemResponse(productName, variantName, quantity, unitPrice, total, note, groups)
