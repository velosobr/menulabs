package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.shared.ProductVariant
import io.github.velosobr.menulabs.shared.SelectedOption
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.priceProduct

data class StartingPrice(val value: Money, val dependsOnChoices: Boolean)

/** The lowest price among the choices that the product requires. `null` when it cannot be ordered. */
internal fun Product.startingPrice(): StartingPrice? {
    val prices = variants.ifEmpty { listOf(null) }.flatMap { variant ->
        listOfNotNull(priceOfRequired(variant) { it.minorUnits }, priceOfRequired(variant) { -it.minorUnits })
    }
    val lowest = prices.minOrNull() ?: return null
    return StartingPrice(lowest, dependsOnChoices = prices.max() > lowest)
}

/** The first size, in the order of the store, that still can be ordered. */
internal val Product.initialVariant: ProductVariant? get() = variants.firstOrNull(::canBeOrderedIn)

internal fun Product.canBeOrderedIn(variant: ProductVariant): Boolean =
    copy(available = true).priceOfRequired(variant) { it.minorUnits } != null

internal fun Product.withEverythingAvailable(): Product = copy(
    available = true,
    variants = variants.map { it.copy(available = true) },
    groups = groups.map { group -> group.copy(options = group.options.map { it.copy(available = true) }) },
)

private fun Product.priceOfRequired(variant: ProductVariant?, order: (Money) -> Long): Money? {
    val options = groups.flatMap { group ->
        val minimum = variant?.groupOverrides?.get(group.id)?.min ?: group.min
        group.choose(minimum, order)
    }
    return when (val price = priceProduct(this, ProductSelection(variant?.id, options))) {
        is Validated.Valid -> price.value.unitPrice
        is Validated.Invalid -> null
    }
}

private fun OptionGroup.choose(units: Int, order: (Money) -> Long): List<SelectedOption> {
    if (units == 0) return emptyList()
    val sorted = options.filter { it.available }.sortedBy { order(it.price) }
    return if (allowRepeat) {
        sorted.take(1).map { SelectedOption(id, it.id, units) }
    } else {
        sorted.take(units).map { SelectedOption(id, it.id, quantity = 1) }
    }
}
