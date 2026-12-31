package io.github.velosobr.menulabs.catalog

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpMethod
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode

class MenuAvailabilityTest : CatalogTest() {

    private lateinit var products: List<JsonNode>

    @BeforeEach
    fun createProducts() {
        val category = createCategory("Panquecas")
        products = List(3) {
            createProduct(category, productWith(listOf(group()), listOf(variant("p", "P", 1500), variant("g", "G", 2500)), price = null))
        }
    }

    @Test
    fun `one tap covers the same option in every product, and another one brings it back`() {
        val honey = products.map { target(it.id, ""","groupId":"caldas","optionId":"mel"""") }

        change(honey, available = false).expectStatus().isNoContent
        assertEquals(List(3) { listOf(false, true) }, menuProducts().map { product -> product["groups"][0]["options"].values().map { it["available"].asBoolean() } })

        change(honey, available = true).expectStatus().isNoContent
        assertEquals(products, menuProducts())
    }

    @Test
    fun `a product and a size sell out without a new version`() {
        change(listOf(target(products[0].id), target(products[1].id, ""","variantId":"g"""")), available = false).expectStatus().isNoContent

        val saved = menuProducts()
        assertEquals(listOf(false, true, true), saved.map { it["available"].asBoolean() })
        assertEquals(listOf(true, false), saved[1]["variants"].values().map { it["available"].asBoolean() })
        assertEquals(listOf(true, true), saved[0]["variants"].values().map { it["available"].asBoolean() })
        assertEquals(listOf(1, 1, 1), saved.map { it["version"].asInt() })
    }

    @Test
    fun `simultaneous taps in the same product are all kept`() {
        val targets = listOf("", ""","variantId":"p"""", ""","variantId":"g"""", ""","groupId":"caldas","optionId":"mel"""", ""","groupId":"caldas","optionId":"doce-de-leite"""")

        val statuses = atTheSameTime(targets.size) { change(listOf(target(products[0].id, targets[it])), available = false).status() }

        assertEquals(List(5) { 204 }, statuses)
        val saved = menuProducts()[0]
        val everything = listOf(saved) + saved["variants"].values() + saved["groups"][0]["options"].values()
        assertEquals(List(5) { false }, everything.map { it["available"].asBoolean() })
    }

    @ParameterizedTest
    @ValueSource(strings = [""","variantId":"xg"""", ""","groupId":"caldas","optionId":"nata"""", ""","groupId":"molhos","optionId":"mel""""])
    fun `a target that does not exist changes nothing`(part: String) {
        val answer = change(listOf(target(products[0].id), target(products[1].id, part)), available = false)

        assertEquals("NOT_FOUND", answer.code(expectedStatus = 404))
        assertEquals(products, menuProducts())
    }

    @Test
    fun `the product of another store is not found`() {
        val (otherStore, otherOwner) = openOtherStore()
        val foreign = createProduct(createCategory("Pastéis", otherStore, otherOwner), simpleProduct("Pastel"), otherStore, otherOwner)

        assertEquals("NOT_FOUND", change(listOf(target(products[0].id), target(foreign.id)), available = false).code(expectedStatus = 404))

        assertEquals(products, menuProducts())
        assertEquals(foreign, menu(otherStore, otherOwner)["categories"][0]["products"][0])
    }

    @ParameterizedTest
    @ValueSource(strings = [""","groupId":"caldas"""", ""","optionId":"mel"""", ""","variantId":"p","groupId":"caldas","optionId":"mel""""])
    fun `a target that mixes things is refused`(part: String) {
        val problem = change(listOf(target(products[0].id), target(products[1].id, part)), available = false).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"targets[1]"}]"""), problem["errors"])
        assertEquals(products, menuProducts())
    }

    @Test
    fun `a request has from 1 to 100 targets`() {
        listOf(emptyList(), List(101) { target(products[0].id) }).forEach { targets ->
            assertEquals("VALIDATION_FAILED", change(targets, available = false).code(expectedStatus = 400))
        }
        assertEquals(products, menuProducts())
    }

    private fun menuProducts(): List<JsonNode> = menu()["categories"][0]["products"].values().toList()

    private fun target(productId: String, part: String = "") = """{"productId":"$productId"$part}"""

    private fun change(targets: List<String>, available: Boolean): RestTestClient.ResponseSpec =
        manage(HttpMethod.PUT, "menu/availability", """{"targets":[${targets.joinToString()}],"available":$available}""")
}
