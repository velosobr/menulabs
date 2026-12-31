package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.stores.StoresTest
import org.junit.jupiter.api.BeforeEach
import org.springframework.http.HttpMethod
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.util.UUID

abstract class CatalogTest : StoresTest() {

    protected lateinit var owner: String
    protected lateinit var store: String

    @BeforeEach
    fun openStore() {
        owner = openAccount()
        store = createStore(owner).json(expectedStatus = 201).id
    }

    protected fun manage(method: HttpMethod, path: String, body: String? = null, storeId: String = store, accessToken: String = owner) =
        send(method, "/stores/$storeId/$path", accessToken, body)

    protected fun menu(storeId: String = store, accessToken: String = owner): JsonNode =
        manage(HttpMethod.GET, "menu", storeId = storeId, accessToken = accessToken).json(expectedStatus = 200)

    protected fun createCategory(name: String, storeId: String = store, accessToken: String = owner): String =
        manage(HttpMethod.POST, "categories", """{"name":"$name"}""", storeId, accessToken).json(expectedStatus = 201).id

    protected fun postProduct(categoryId: String, product: String, storeId: String = store, accessToken: String = owner): RestTestClient.ResponseSpec =
        manage(HttpMethod.POST, "products", """{"categoryId":"$categoryId","product":$product}""", storeId, accessToken)

    protected fun createProduct(categoryId: String, product: String, storeId: String = store, accessToken: String = owner): JsonNode =
        postProduct(categoryId, product, storeId, accessToken).json(expectedStatus = 201)

    protected fun openOtherStore(): Pair<String, String> {
        val otherOwner = openAccount()
        return createStore(otherOwner, "outra-${UUID.randomUUID().toString().take(13)}").json(expectedStatus = 201).id to otherOwner
    }

    /** One line for each category, such as `Lanches: X-salada, Bauru`. */
    protected fun outline(menu: JsonNode = menu()): List<String> = menu["categories"].values().map { category ->
        "${category["name"].asString()}: ${category["products"].values().joinToString { it["name"].asString() }}"
    }
}

fun simpleProduct(name: String = "Sopa de abóbora", price: Long = 1800, featured: Boolean = false, imageId: String? = null) =
    """{"name":"$name","price":$price,"variants":[],"groups":[],"featured":$featured,"imageId":${imageId?.let { "\"$it\"" }}}"""

fun option(id: String, name: String, price: Long) = """{"id":"$id","name":"$name","price":$price}"""

fun group(
    id: String = "caldas",
    min: Int = 0,
    max: Int = 2,
    includedQuantity: Int = 0,
    allowRepeat: Boolean = false,
    options: List<String> = listOf(option("mel", "Mel", 200), option("doce-de-leite", "Doce de leite", 300)),
) = """
    {"id":"$id","name":"Caldas","min":$min,"max":$max,"includedQuantity":$includedQuantity,"allowRepeat":$allowRepeat,
     "options":[${options.joinToString()}]}
"""

fun variant(id: String, name: String, price: Long, groupOverrides: String = "{}") =
    """{"id":"$id","name":"$name","price":$price,"groupOverrides":$groupOverrides}"""

fun productWith(groups: List<String> = emptyList(), variants: List<String> = emptyList(), price: Long? = 1500, name: String = "Panqueca", featured: Boolean = false) =
    """{"name":"$name","price":$price,"variants":[${variants.joinToString()}],"groups":[${groups.joinToString()}],"featured":$featured}"""
