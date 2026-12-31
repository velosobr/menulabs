package io.github.velosobr.menulabs.catalog

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import org.springframework.test.web.servlet.client.RestTestClient

class MenuOrderTest : CatalogTest() {

    private lateinit var soups: String
    private lateinit var drinks: String
    private lateinit var pumpkin: String
    private lateinit var peas: String
    private lateinit var tea: String

    @BeforeEach
    fun createMenu() {
        soups = createCategory("Sopas")
        drinks = createCategory("Bebidas")
        pumpkin = createProduct(soups, simpleProduct("Abóbora", featured = true)).id
        peas = createProduct(soups, simpleProduct("Ervilha")).id
        tea = createProduct(drinks, simpleProduct("Chá", featured = true)).id
    }

    @Test
    fun `categories and products follow the order of the screen`() {
        reorder(drinks to listOf(tea), soups to listOf(peas, pumpkin)).expectStatus().isNoContent

        assertEquals(listOf("Bebidas: Chá", "Sopas: Ervilha, Abóbora"), outline())
        assertEquals(listOf("Chá true 1", "Ervilha false 1", "Abóbora true 1"), highlights())
        createProduct(drinks, simpleProduct("Suco"))
        createProduct(soups, simpleProduct("Milho"))
        assertEquals(listOf("Bebidas: Chá, Suco", "Sopas: Ervilha, Abóbora, Milho"), outline())
    }

    @Test
    fun `a product that changes category is no longer the highlight, and the one that was there stays`() {
        reorder(soups to listOf(peas), drinks to listOf(pumpkin, tea)).expectStatus().isNoContent

        assertEquals(listOf("Sopas: Ervilha", "Bebidas: Abóbora, Chá"), outline())
        assertEquals(listOf("Ervilha false 1", "Abóbora false 2", "Chá true 1"), highlights())
    }

    @Test
    fun `an order from before another screen changed the menu is refused`() {
        val desserts = createCategory("Sobremesas")

        listOf(
            { createProduct(soups, simpleProduct("Milho")) },
            { manage(HttpMethod.DELETE, "products/$tea").expectStatus().isNoContent },
            { createCategory("Lanches") },
            { manage(HttpMethod.DELETE, "categories/$desserts").expectStatus().isNoContent },
        ).forEach { change ->
            val before = currentOrder().reversed().toTypedArray()
            change()
            val saved = outline()

            assertEquals("EDIT_CONFLICT", reorder(*before).code(expectedStatus = 409))

            assertEquals(saved, outline())
        }
    }

    @Test
    fun `something repeated is refused`() {
        listOf(
            reorder(soups to listOf(pumpkin, peas, tea), drinks to listOf(tea)),
            reorder(soups to listOf(pumpkin, peas), drinks to listOf(tea), drinks to emptyList()),
        ).forEach { answer ->
            assertEquals(parse("""[{"code":"INVALID_FIELD","path":"categories"}]"""), answer.json(expectedStatus = 400)["errors"])
        }
        assertEquals(listOf("Sopas: Abóbora, Ervilha", "Bebidas: Chá"), outline())
    }

    @Test
    fun `reordering while products are created loses none of them`() {
        val statuses = atTheSameTime(6) { index ->
            if (index % 2 == 0) {
                reorder(drinks to listOf(tea), soups to listOf(peas, pumpkin)).status()
            } else {
                postProduct(soups, simpleProduct("Nova $index")).status()
            }
        }

        assertEquals(List(3) { 201 }, statuses.filterIndexed { index, _ -> index % 2 == 1 })
        assertEquals(6, menu()["categories"].values().sumOf { it["products"].size() })
    }

    private fun currentOrder(): List<Pair<String, List<String>>> =
        menu()["categories"].values().map { category -> category.id to category["products"].values().map { it.id } }

    private fun reorder(vararg order: Pair<String, List<String>>): RestTestClient.ResponseSpec {
        val categories = order.joinToString { (id, products) -> """{"id":"$id","productIds":[${products.joinToString { "\"$it\"" }}]}""" }
        return manage(HttpMethod.PUT, "menu/order", """{"categories":[$categories]}""")
    }

    private fun highlights(): List<String> = menu()["categories"].values().flatMap { it["products"].values() }
        .map { "${it["name"].asString()} ${it["featured"]} ${it["version"]}" }
}
