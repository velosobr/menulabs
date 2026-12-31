package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant
import java.util.UUID

data class MenuCategory(val id: String, val name: String, val products: List<MenuProduct> = emptyList())

data class MenuProduct(
    val product: Product,
    val version: Int,
    val categoryId: String,
    val description: String?,
    val allergens: String?,
    val imageId: UUID?,
    val featured: Boolean,
)

data class ProductChange(
    val name: String,
    val description: String? = null,
    val allergens: String? = null,
    val imageId: UUID? = null,
    val featured: Boolean = false,
    val price: Money? = null,
    val variants: List<ProductVariant> = emptyList(),
    val groups: List<OptionGroup> = emptyList(),
)
