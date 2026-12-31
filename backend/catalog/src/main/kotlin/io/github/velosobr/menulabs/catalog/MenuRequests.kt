package io.github.velosobr.menulabs.catalog

import jakarta.validation.constraints.Size

data class MenuOrderRequest(val categories: List<CategoryOrderRequest>)

data class CategoryOrderRequest(val id: String, val productIds: List<String>)

data class AvailabilityRequest(@field:Size(min = 1, max = 100) val targets: List<AvailabilityTargetRequest>, val available: Boolean)

data class AvailabilityTargetRequest(val productId: String, val variantId: String?, val groupId: String?, val optionId: String?)

internal fun MenuOrderRequest.toCategoryOrders(): List<CategoryOrder> {
    val ids = categories.map { it.id }
    val productIds = categories.flatMap { it.productIds }
    if (ids.distinct() != ids || productIds.distinct() != productIds) throw invalidFields(listOf("categories"))
    return categories.map { CategoryOrder(it.id, it.productIds) }
}

internal fun AvailabilityRequest.toTargets(): List<AvailabilityTarget> {
    val converted = targets.map { it.toTarget() }
    val invalid = converted.indices.filter { converted[it] == null }
    if (invalid.isNotEmpty()) throw invalidFields(invalid.map { "targets[$it]" })
    return converted.filterNotNull()
}

private fun AvailabilityTargetRequest.toTarget(): AvailabilityTarget? = when {
    variantId == null && groupId == null && optionId == null -> AvailabilityTarget.WholeProduct(productId)
    variantId != null && groupId == null && optionId == null -> AvailabilityTarget.Variant(productId, variantId)
    variantId == null && groupId != null && optionId != null -> AvailabilityTarget.GroupOption(productId, groupId, optionId)
    else -> null
}
