package io.github.velosobr.menulabs.shared

import io.github.velosobr.menulabs.shared.DomainErrorCode.GROUP_ABOVE_MAX
import io.github.velosobr.menulabs.shared.DomainErrorCode.GROUP_BELOW_MIN
import io.github.velosobr.menulabs.shared.DomainErrorCode.INVALID_QUANTITY
import io.github.velosobr.menulabs.shared.DomainErrorCode.OPTION_NOT_REPEATABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.OPTION_UNAVAILABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.PRODUCT_UNAVAILABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.VARIANT_REQUIRED
import io.github.velosobr.menulabs.shared.DomainErrorCode.VARIANT_UNAVAILABLE

public data class ProductSelection(
    val variantId: String? = null,
    val options: List<SelectedOption> = emptyList(),
)

public data class SelectedOption(val groupId: String, val optionId: String, val quantity: Int)

public data class ProductPrice(val unitPrice: Money, val groupCharges: Map<String, Money>)

public fun priceProduct(product: Product?, selection: ProductSelection): Validated<ProductPrice> {
    if (product == null || !product.available) return invalid(DomainError(PRODUCT_UNAVAILABLE, "productId"))

    val variant = product.variants.find { it.id == selection.variantId }
    if (selection.variantId == null && product.variants.isNotEmpty()) return invalid(DomainError(VARIANT_REQUIRED, "variantId"))
    if (selection.variantId != null && variant?.available != true) return invalid(DomainError(VARIANT_UNAVAILABLE, "variantId"))

    val groups = product.groups.map { it.with(variant?.groupOverrides?.get(it.id)) }
    if (groups.any { !it.canBeFilled() }) return invalid(DomainError(PRODUCT_UNAVAILABLE, "productId"))

    val errors = selectionErrors(groups, selection.options)
    if (errors.isNotEmpty()) return Validated.Invalid(errors)

    val charges = groups.associate { group -> group.id to group.chargeOf(selection.options.filter { it.groupId == group.id }) }
    val basePrice = checkNotNull(variant?.price ?: product.price)
    return Validated.Valid(ProductPrice(basePrice + charges.values.sum(), charges))
}

private fun invalid(error: DomainError) = Validated.Invalid(listOf(error))

private fun OptionGroup.canBeFilled(): Boolean {
    val available = options.count { it.available }
    return if (allowRepeat) min == 0 || available > 0 else available >= min
}

private fun selectionErrors(groups: List<OptionGroup>, selected: List<SelectedOption>): List<DomainError> {
    val optionErrors = selected.groupBy { it.groupId to it.optionId }.mapNotNull { (key, entries) ->
        val (groupId, optionId) = key
        val group = groups.find { it.id == groupId }
        val path = "options.$groupId.$optionId"
        val invalidQuantity = entries.find { it.quantity < 1 }?.quantity
        when {
            group?.options?.find { it.id == optionId }?.available != true -> DomainError(OPTION_UNAVAILABLE, path)
            invalidQuantity != null ->
                DomainError(INVALID_QUANTITY, path, mapOf("min" to 1L, "actual" to invalidQuantity.toLong()))
            entries.units() > 1 && !group.allowRepeat -> DomainError(OPTION_NOT_REPEATABLE, path)
            else -> null
        }
    }
    val groupErrors = groups.mapNotNull { group ->
        val units = selected.filter { it.groupId == group.id && it.quantity > 0 }.units()
        val path = "options.${group.id}"
        when {
            units < group.min -> DomainError(GROUP_BELOW_MIN, path, mapOf("min" to group.min.toLong(), "actual" to units))
            units > group.max -> DomainError(GROUP_ABOVE_MAX, path, mapOf("max" to group.max.toLong(), "actual" to units))
            else -> null
        }
    }
    return optionErrors + groupErrors
}

private fun List<SelectedOption>.units(): Long = sumOf { it.quantity.toLong() }

private fun OptionGroup.chargeOf(selected: List<SelectedOption>): Money {
    val prices = options.associate { it.id to it.price }
    return selected
        .flatMap { entry -> List(entry.quantity) { prices.getValue(entry.optionId) } }
        .sortedDescending()
        .drop(includedQuantity)
        .sum()
}
