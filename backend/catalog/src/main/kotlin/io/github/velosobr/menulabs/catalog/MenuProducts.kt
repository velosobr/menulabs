package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.media.UnknownImageException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.Product
import org.springframework.stereotype.Service
import java.util.UUID

private const val MAX_PRODUCTS = 250

@Service
class MenuProducts(
    private val storeTransactions: StoreTransactions,
    private val menuRepository: MenuRepository,
    private val storeImages: StoreImages,
) {

    fun createProduct(storeId: StoreId, categoryId: String, change: ProductChange, id: String = "${UUID.randomUUID()}"): MenuProduct =
        storeTransactions.inStore(storeId) {
            menuRepository.lockMenu(storeId)
            if (!menuRepository.existsCategory(storeId, categoryId)) throw invalidFields(listOf("categoryId"))
            if (menuRepository.countProducts(storeId) >= MAX_PRODUCTS) throw menuLimitReached()
            useImage(storeId, id, change.imageId)
            if (change.featured) menuRepository.removeHighlight(storeId, categoryId)
            change.toProduct(id, version = 1, categoryId).also { menuRepository.insertLastProduct(storeId, it) }
        }

    fun changeProduct(storeId: StoreId, productId: String, version: Int, change: ProductChange): MenuProduct = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        val current = menuRepository.findProducts(storeId, setOf(productId)).firstOrNull() ?: throw notFound()
        if (current.version != version) throw editConflict()
        useImage(storeId, productId, change.imageId)
        if (change.featured && !current.featured) menuRepository.removeHighlight(storeId, current.categoryId)
        val changed = change.toProduct(productId, version + 1, current.categoryId)
        changed.copy(product = changed.product.withAvailabilityOf(current.product)).also { menuRepository.updateProduct(storeId, it) }
    }

    fun deleteProduct(storeId: StoreId, productId: String) = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        if (!menuRepository.deleteProduct(storeId, productId)) throw notFound()
        useImage(storeId, productId, imageId = null)
    }

    private fun useImage(storeId: StoreId, productId: String, imageId: UUID?) {
        try {
            storeImages.useImages(storeId, "product:$productId", setOfNotNull(imageId))
        } catch (_: UnknownImageException) {
            throw invalidFields(listOf("product.imageId"))
        }
    }
}

private fun ProductChange.toProduct(id: String, version: Int, categoryId: String) = MenuProduct(
    product = Product(id, name.trim(), available = true, price, variants, groups),
    version = version,
    categoryId = categoryId,
    description = description.trimmedOrNull(),
    allergens = allergens.trimmedOrNull(),
    imageId = imageId,
    featured = featured,
)

private fun String?.trimmedOrNull(): String? = this?.trim()?.ifEmpty { null }
