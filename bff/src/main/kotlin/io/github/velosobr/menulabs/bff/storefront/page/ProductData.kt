package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Product

/** What `priceProduct`, in `rules-ts/`, reads in the browser. */
internal class ProductData(
    val id: String,
    val available: Boolean,
    val price: Long?,
    val variants: List<VariantData>,
    val groups: List<GroupData>,
)

internal class VariantData(val id: String, val price: Long, val available: Boolean)

internal class GroupData(
    val id: String,
    val min: Int,
    val max: Int,
    val includedQuantity: Int,
    val allowRepeat: Boolean,
    val options: List<OptionData>,
)

internal class OptionData(val id: String, val price: Long, val available: Boolean)

// TODO(site-assembly): send the limits that change with the size, and show them in the text of each group.
internal fun Product.toData() = ProductData(
    id = id,
    available = available,
    price = price?.minorUnits,
    variants = variants.map { VariantData(it.id, it.price.minorUnits, it.available) },
    groups = groups.map { group ->
        GroupData(
            group.id,
            group.min,
            group.max,
            group.includedQuantity,
            group.allowRepeat,
            group.options.map { OptionData(it.id, it.price.minorUnits, it.available) },
        )
    },
)
