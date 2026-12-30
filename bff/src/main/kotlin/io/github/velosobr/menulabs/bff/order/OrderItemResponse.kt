package io.github.velosobr.menulabs.bff.order

import io.github.velosobr.menulabs.bff.backend.BackendOrderItem

// TODO(be-orders): fill the variant, the note and the groups.
data class OrderItemResponse(
    val productName: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Long,
    val total: Long,
    val note: String?,
    val groups: List<Nothing>,
)

fun BackendOrderItem.toResponse() = OrderItemResponse(
    productName = productName,
    variantName = null,
    quantity = quantity,
    unitPrice = unitPrice,
    total = total,
    note = null,
    groups = emptyList(),
)
