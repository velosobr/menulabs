package io.github.velosobr.menulabs.bff.storefront.page

import com.fasterxml.jackson.annotation.JsonInclude
import io.github.velosobr.menulabs.shared.Product

/** What `priceProduct`, in `rules-ts/`, reads in the browser. */
internal class ProductData(
    val id: String,
    val available: Boolean,
    val price: Long?,
    val variants: List<VariantData>,
    val groups: List<GroupData>,
)

internal class VariantData(val id: String, val price: Long, val available: Boolean, val groupOverrides: Map<String, LimitsData>)

@JsonInclude(JsonInclude.Include.NON_NULL)
internal class LimitsData(val min: Int?, val max: Int?, val includedQuantity: Int?)

internal class GroupData(
    val id: String,
    val min: Int,
    val max: Int,
    val includedQuantity: Int,
    val allowRepeat: Boolean,
    val options: List<OptionData>,
)

internal class OptionData(val id: String, val price: Long, val available: Boolean)

internal fun Product.toData() = ProductData(
    id = id,
    available = available,
    price = price?.minorUnits,
    variants = variants.map { variant ->
        val overrides = variant.groupOverrides.mapValues { (_, limits) -> LimitsData(limits.min, limits.max, limits.includedQuantity) }
        VariantData(variant.id, variant.price.minorUnits, variant.available, overrides)
    },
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
