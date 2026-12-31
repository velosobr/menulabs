package io.github.velosobr.menulabs.catalog

import com.fasterxml.jackson.annotation.JsonInclude
import io.github.velosobr.menulabs.common.media.StoreImage
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.stereotype.Component
import java.util.UUID

data class MenuResponse(val categories: List<CategoryResponse>)

data class CategoryResponse(val id: String, val name: String, val products: List<ProductResponse>)

data class ProductResponse(
    val id: String,
    val version: Int,
    val name: String,
    val description: String?,
    val allergens: String?,
    val image: StoreImage?,
    val featured: Boolean,
    val available: Boolean,
    val price: Long?,
    val variants: List<VariantResponse>,
    val groups: List<OptionGroupResponse>,
)

data class VariantResponse(
    val id: String,
    val name: String,
    val price: Long,
    val available: Boolean,
    val groupOverrides: Map<String, GroupOverrideResponse>,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class GroupOverrideResponse(val min: Int?, val max: Int?, val includedQuantity: Int?)

data class OptionGroupResponse(
    val id: String,
    val name: String,
    val min: Int,
    val max: Int,
    val includedQuantity: Int,
    val allowRepeat: Boolean,
    val options: List<OptionResponse>,
)

data class OptionResponse(val id: String, val name: String, val price: Long, val available: Boolean)

@Component
class MenuResponses(private val storeImages: StoreImages) {

    fun menuOf(storeId: StoreId, categories: List<MenuCategory>): MenuResponse {
        val images = storeImages.findImages(storeId, categories.flatMap { it.products }.mapNotNull { it.imageId }.toSet())
        return MenuResponse(categories.map { category -> CategoryResponse(category.id, category.name, category.products.map { it.toResponse(images) }) })
    }

    fun productOf(storeId: StoreId, product: MenuProduct): ProductResponse =
        product.toResponse(storeImages.findImages(storeId, setOfNotNull(product.imageId)))
}

private fun MenuProduct.toResponse(images: Map<UUID, StoreImage>) = ProductResponse(
    id = product.id,
    version = version,
    name = product.name,
    description = description,
    allergens = allergens,
    image = images[imageId],
    featured = featured,
    available = product.available,
    price = product.price?.minorUnits,
    variants = product.variants.map { variant ->
        val overrides = variant.groupOverrides.mapValues { (_, limits) -> GroupOverrideResponse(limits.min, limits.max, limits.includedQuantity) }
        VariantResponse(variant.id, variant.name, variant.price.minorUnits, variant.available, overrides)
    },
    groups = product.groups.map { group ->
        val options = group.options.map { OptionResponse(it.id, it.name, it.price.minorUnits, it.available) }
        OptionGroupResponse(group.id, group.name, group.min, group.max, group.includedQuantity, group.allowRepeat, options)
    },
)
