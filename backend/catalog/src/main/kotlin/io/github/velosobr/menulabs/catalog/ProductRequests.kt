package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.shared.GroupOverride
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.util.UUID

private const val ID_PATTERN = "^[A-Za-z0-9_-]{1,64}$"
private const val MAX_PRICE = 9_999_999L
private const val MAX_UNITS = OptionGroup.MAX_UNITS.toLong()
private const val MAX_OPTIONS_PER_PRODUCT = 200

data class CreateProductRequest(val categoryId: String, @field:Valid val product: ProductDetails)

data class UpdateProductRequest(@field:Min(1) val version: Int, @field:Valid val product: ProductDetails)

data class ProductDetails(
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:Size(max = 500) val description: String?,
    @field:Size(max = 300) val allergens: String?,
    val imageId: UUID?,
    val featured: Boolean = false,
    @field:Min(0) @field:Max(MAX_PRICE) val price: Long?,
    @field:Valid @field:Size(max = 20) val variants: List<ProductVariantRequest>,
    @field:Valid @field:Size(max = Product.MAX_GROUPS) val groups: List<OptionGroupRequest>,
)

data class ProductVariantRequest(
    @field:Pattern(regexp = ID_PATTERN) val id: String,
    @field:NotBlank @field:Size(max = 40) val name: String,
    @field:Min(0) @field:Max(MAX_PRICE) val price: Long,
    @field:Valid val groupOverrides: Map<String, GroupOverrideRequest>,
)

data class GroupOverrideRequest(
    @field:Min(0) @field:Max(MAX_UNITS) val min: Int?,
    @field:Min(1) @field:Max(MAX_UNITS) val max: Int?,
    @field:Min(0) @field:Max(MAX_UNITS) val includedQuantity: Int?,
)

data class OptionGroupRequest(
    @field:Pattern(regexp = ID_PATTERN) val id: String,
    @field:NotBlank @field:Size(max = 60) val name: String,
    @field:Min(0) @field:Max(MAX_UNITS) val min: Int,
    @field:Min(1) @field:Max(MAX_UNITS) val max: Int,
    @field:Min(0) @field:Max(MAX_UNITS) val includedQuantity: Int,
    val allowRepeat: Boolean,
    @field:Valid @field:Size(min = 1, max = 60) val options: List<OptionRequest>,
)

data class OptionRequest(
    @field:Pattern(regexp = ID_PATTERN) val id: String,
    @field:NotBlank @field:Size(max = 60) val name: String,
    @field:Min(0) @field:Max(MAX_PRICE) val price: Long,
)

internal fun ProductDetails.toChange(): ProductChange {
    val inconsistent = inconsistentFields()
    if (inconsistent.isNotEmpty()) throw invalidFields(inconsistent.map { "product.$it" })
    return ProductChange(
        name = name,
        description = description,
        allergens = allergens,
        imageId = imageId,
        featured = featured,
        price = price?.let(::Money),
        variants = variants.map { variant ->
            val overrides = variant.groupOverrides.mapValues { (_, limits) -> GroupOverride(limits.min, limits.max, limits.includedQuantity) }
            ProductVariant(variant.id, variant.name.trim(), Money(variant.price), available = true, overrides)
        },
        groups = groups.map { group ->
            val options = group.options.map { Option(it.id, it.name.trim(), Money(it.price), available = true) }
            OptionGroup(group.id, group.name.trim(), group.min, group.max, group.includedQuantity, group.allowRepeat, options)
        },
    )
}

private fun ProductDetails.inconsistentFields(): List<String> = buildList {
    if ((price == null) == variants.isEmpty()) add("price")
    addAll(repeatedIds("variants", variants.map { it.id }))
    addAll(repeatedIds("groups", groups.map { it.id }))
    if (groups.sumOf { it.options.size } > MAX_OPTIONS_PER_PRODUCT) add("groups")
    groups.forEachIndexed { index, group ->
        addAll(repeatedIds("groups[$index].options", group.options.map { it.id }))
        addAll(group.impossibleLimits().map { "groups[$index].$it" })
    }
    variants.forEachIndexed { index, variant ->
        variant.groupOverrides.forEach { (groupId, limits) ->
            val group = groups.find { it.id == groupId }
            if (group == null || group.with(limits).impossibleLimits().isNotEmpty()) add("variants[$index].groupOverrides[$groupId]")
        }
    }
}

private fun repeatedIds(path: String, ids: List<String>): List<String> =
    ids.indices.filter { ids.indexOf(ids[it]) < it }.map { "$path[$it].id" }

private fun OptionGroupRequest.with(limits: GroupOverrideRequest) =
    copy(min = limits.min ?: min, max = limits.max ?: max, includedQuantity = limits.includedQuantity ?: includedQuantity)

private fun OptionGroupRequest.impossibleLimits(): List<String> = listOfNotNull(
    "min".takeIf { min > max || (!allowRepeat && min > options.size) },
    "includedQuantity".takeIf { includedQuantity > max },
)
