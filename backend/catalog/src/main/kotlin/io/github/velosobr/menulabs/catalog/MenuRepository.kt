package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

data class ProductPlace(val productId: String, val categoryId: String)

@Repository
class MenuRepository(private val jdbcClient: JdbcClient, private val optionsDocument: OptionsDocument) {

    /** Makes simultaneous changes of the same menu wait for each other, until the end of the transaction. */
    fun lockMenu(storeId: StoreId) {
        jdbcClient.sql("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))")
            .param("menu of ${storeId.value}")
            .query { _, _ -> true }
            .single()
    }

    fun findMenu(storeId: StoreId): List<MenuCategory> =
        jdbcClient.sql(
            """
            SELECT c.id AS section_id, c.name AS section_name, p.*
            FROM catalog.categories c LEFT JOIN catalog.products p ON p.store_id = c.store_id AND p.category_id = c.id
            WHERE c.store_id = ?
            ORDER BY c.position, c.id, p.position, p.id
            """,
        )
            .param(storeId.value)
            .query { row, _ ->
                val product = row.getString("id")?.let { row.toProduct() }
                MenuCategory(row.getString("section_id"), row.getString("section_name"), listOfNotNull(product))
            }
            .list()
            .groupBy { it.id }
            .values
            .map { rows -> rows.first().copy(products = rows.flatMap { it.products }) }

    fun countCategories(storeId: StoreId): Int =
        jdbcClient.sql("SELECT count(*) FROM catalog.categories WHERE store_id = ?").param(storeId.value).query(Int::class.java).single()

    fun existsCategory(storeId: StoreId, categoryId: String): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM catalog.categories WHERE store_id = ? AND id = ?)")
            .params(storeId.value, categoryId)
            .query(Boolean::class.java)
            .single()

    fun insertLastCategory(storeId: StoreId, category: MenuCategory) {
        jdbcClient.sql(
            """
            INSERT INTO catalog.categories (store_id, id, name, position)
            SELECT :storeId, :id, :name, coalesce(max(position), 0) + 1 FROM catalog.categories WHERE store_id = :storeId
            """,
        )
            .param("storeId", storeId.value)
            .param("id", category.id)
            .param("name", category.name)
            .update()
    }

    fun renameCategory(storeId: StoreId, categoryId: String, name: String): Boolean =
        jdbcClient.sql("UPDATE catalog.categories SET name = ? WHERE store_id = ? AND id = ?")
            .params(name, storeId.value, categoryId)
            .update() == 1

    fun deleteCategory(storeId: StoreId, categoryId: String): Boolean =
        jdbcClient.sql("DELETE FROM catalog.categories WHERE store_id = ? AND id = ?").params(storeId.value, categoryId).update() == 1

    fun countProducts(storeId: StoreId): Int =
        jdbcClient.sql("SELECT count(*) FROM catalog.products WHERE store_id = ?").param(storeId.value).query(Int::class.java).single()

    fun existsProductIn(storeId: StoreId, categoryId: String): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM catalog.products WHERE store_id = ? AND category_id = ?)")
            .params(storeId.value, categoryId)
            .query(Boolean::class.java)
            .single()

    fun insertLastProduct(storeId: StoreId, product: MenuProduct) {
        jdbcClient.sql(
            """
            INSERT INTO catalog.products (
                store_id, id, category_id, position, version, name, description, allergens, image_id, featured, available, price, variants, groups
            )
            SELECT
                :storeId, :id, :categoryId, coalesce(max(position), 0) + 1, :version, :name, :description, :allergens, :imageId, :featured,
                :available, :price, CAST(:variants AS jsonb), CAST(:groups AS jsonb)
            FROM catalog.products WHERE store_id = :storeId AND category_id = :categoryId
            """,
        ).params(columnsOf(storeId, product)).update()
    }

    fun findProducts(storeId: StoreId, productIds: Set<String>): List<MenuProduct> {
        if (productIds.isEmpty()) return emptyList()
        return jdbcClient.sql("SELECT * FROM catalog.products WHERE store_id = :storeId AND id IN (:productIds)")
            .param("storeId", storeId.value)
            .param("productIds", productIds)
            .query { row, _ -> row.toProduct() }
            .list()
    }

    fun updateProduct(storeId: StoreId, product: MenuProduct) {
        jdbcClient.sql(
            """
            UPDATE catalog.products
            SET version = :version, name = :name, description = :description, allergens = :allergens, image_id = :imageId, featured = :featured,
                available = :available, price = :price, variants = CAST(:variants AS jsonb), groups = CAST(:groups AS jsonb)
            WHERE store_id = :storeId AND id = :id
            """,
        ).params(columnsOf(storeId, product)).update()
    }

    fun deleteProduct(storeId: StoreId, productId: String): Boolean =
        jdbcClient.sql("DELETE FROM catalog.products WHERE store_id = ? AND id = ?").params(storeId.value, productId).update() == 1

    fun updateCategoryOrder(storeId: StoreId, categoryIds: List<String>) {
        jdbcClient.sql(
            """
            UPDATE catalog.categories c SET position = placed.position
            FROM unnest(?) WITH ORDINALITY AS placed (id, position)
            WHERE c.store_id = ? AND c.id = placed.id
            """,
        ).params(categoryIds.toTypedArray(), storeId.value).update()
    }

    /** A product that goes to another category is no longer its highlight. */
    fun updateProductOrder(storeId: StoreId, places: List<ProductPlace>) {
        jdbcClient.sql(
            """
            UPDATE catalog.products p
            SET category_id = placed.category_id,
                position = placed.position,
                featured = p.featured AND p.category_id = placed.category_id,
                version = CASE WHEN p.featured AND p.category_id <> placed.category_id THEN p.version + 1 ELSE p.version END
            FROM unnest(?, ?) WITH ORDINALITY AS placed (id, category_id, position)
            WHERE p.store_id = ? AND p.id = placed.id
            """,
        )
            .params(places.map { it.productId }.toTypedArray(), places.map { it.categoryId }.toTypedArray(), storeId.value)
            .update()
    }

    /** Also changes the version, so that an open editor does not take the highlight back. */
    fun removeHighlight(storeId: StoreId, categoryId: String) {
        jdbcClient.sql("UPDATE catalog.products SET featured = false, version = version + 1 WHERE store_id = ? AND category_id = ? AND featured")
            .params(storeId.value, categoryId)
            .update()
    }

    private fun columnsOf(storeId: StoreId, menuProduct: MenuProduct): Map<String, Any?> = with(menuProduct) {
        mapOf(
            "storeId" to storeId.value,
            "id" to product.id,
            "categoryId" to categoryId,
            "version" to version,
            "name" to product.name,
            "description" to description,
            "allergens" to allergens,
            "imageId" to imageId,
            "featured" to featured,
            "available" to product.available,
            "price" to product.price?.minorUnits,
            "variants" to optionsDocument.writeVariants(product.variants),
            "groups" to optionsDocument.writeGroups(product.groups),
        )
    }

    private fun ResultSet.toProduct() = MenuProduct(
        product = Product(
            id = getString("id"),
            name = getString("name"),
            available = getBoolean("available"),
            price = getObject("price", Long::class.javaObjectType)?.let(::Money),
            variants = optionsDocument.readVariants(getString("variants")),
            groups = optionsDocument.readGroups(getString("groups")),
        ),
        version = getInt("version"),
        categoryId = getString("category_id"),
        description = getString("description"),
        allergens = getString("allergens"),
        imageId = getObject("image_id", UUID::class.java),
        featured = getBoolean("featured"),
    )
}
