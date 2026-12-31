package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product

sealed interface AvailabilityTarget {

    val productId: String

    data class WholeProduct(override val productId: String) : AvailabilityTarget

    data class Variant(override val productId: String, val variantId: String) : AvailabilityTarget

    data class GroupOption(override val productId: String, val groupId: String, val optionId: String) : AvailabilityTarget
}

/** Returns `null` when the product does not have the target. */
internal fun Product.withAvailability(target: AvailabilityTarget, available: Boolean): Product? = when (target) {
    is AvailabilityTarget.WholeProduct -> copy(available = available)
    is AvailabilityTarget.Variant ->
        copy(variants = variants.map { if (it.id == target.variantId) it.copy(available = available) else it })
            .takeIf { variants.any { it.id == target.variantId } }
    is AvailabilityTarget.GroupOption ->
        copy(groups = groups.map { if (it.id == target.groupId) it.withOption(target.optionId, available) else it })
            .takeIf { groups.any { group -> group.id == target.groupId && group.options.any { it.id == target.optionId } } }
}

/** What is new stays available. */
internal fun Product.withAvailabilityOf(current: Product): Product {
    val soldOutVariants = current.variants.filterNot { it.available }.map { it.id }.toSet()
    val soldOutOptions = current.groups.flatMap { group -> group.options.filterNot { it.available }.map { group.id to it.id } }.toSet()
    return copy(
        available = current.available,
        variants = variants.map { it.copy(available = it.id !in soldOutVariants) },
        groups = groups.map { group -> group.copy(options = group.options.map { it.copy(available = (group.id to it.id) !in soldOutOptions) }) },
    )
}

private fun OptionGroup.withOption(optionId: String, available: Boolean) =
    copy(options = options.map { if (it.id == optionId) it.copy(available = available) else it })
