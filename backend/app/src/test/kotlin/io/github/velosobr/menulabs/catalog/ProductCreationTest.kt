package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.Money
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.JsonNode
import java.util.UUID

class ProductCreationTest : CatalogTest() {

    @Autowired
    private lateinit var menuProducts: MenuProducts

    private lateinit var category: String

    @BeforeEach
    fun createCategory() {
        category = createCategory("Panquecas")
    }

    @Test
    fun `a complete product comes back as it was sent, available`() {
        val photo = uploadImage(store, owner)
        val sizes = listOf(
            variant("pequena", "Pequena", 1500, """{"caldas":{"max":1}}"""),
            variant("grande", "Grande", 2400, """{"caldas":{"min":1,"max":3,"includedQuantity":2}}"""),
        )

        val created = createProduct(
            category,
            """
            {"name":" Panqueca doce ","description":"Massa de aveia","allergens":"Contém ovo e leite.","imageId":"${photo.id}","featured":true,
             "price":null,"variants":[${sizes.joinToString()}],"groups":[${group(allowRepeat = true)}]}
            """,
        )

        val expected = """
            {"id":${created["id"]},"version":1,"name":"Panqueca doce","description":"Massa de aveia","allergens":"Contém ovo e leite.",
             "image":$photo,"featured":true,"available":true,"price":null,
             "variants":[
               {"id":"pequena","name":"Pequena","price":1500,"available":true,"groupOverrides":{"caldas":{"max":1}}},
               {"id":"grande","name":"Grande","price":2400,"available":true,"groupOverrides":{"caldas":{"min":1,"max":3,"includedQuantity":2}}}],
             "groups":[{"id":"caldas","name":"Caldas","min":0,"max":2,"includedQuantity":0,"allowRepeat":true,"options":[
               {"id":"mel","name":"Mel","price":200,"available":true},
               {"id":"doce-de-leite","name":"Doce de leite","price":300,"available":true}]}]}
        """
        assertEquals(parse(expected), created)
        assertEquals(created, menu()["categories"][0]["products"][0])
    }

    @Test
    fun `new products go to the end of their category`() {
        val drinks = createCategory("Bebidas")
        createProduct(category, simpleProduct("Panqueca de queijo"))
        createProduct(drinks, simpleProduct("Chá gelado"))
        createProduct(category, simpleProduct("Panqueca de banana"))

        assertEquals(listOf("Panquecas: Panqueca de queijo, Panqueca de banana", "Bebidas: Chá gelado"), outline())
    }

    @Test
    fun `a new highlight takes the place of the other one, only in its category`() {
        val drinks = createCategory("Bebidas")
        createProduct(drinks, simpleProduct("Chá gelado", featured = true))
        createProduct(category, simpleProduct("Panqueca de queijo", featured = true))
        createProduct(category, simpleProduct("Panqueca de banana", featured = true))

        val products = menu()["categories"].values().flatMap { it["products"].values() }

        assertEquals(
            listOf("Panqueca de queijo false 2", "Panqueca de banana true 1", "Chá gelado true 1"),
            products.map { "${it["name"].asString()} ${it["featured"]} ${it["version"]}" },
        )
    }

    @TestFactory
    fun `refuses`(): List<DynamicTest> {
        val drinks = List(4) { index -> group("g$index", options = List(51) { option("o$it", "Sabor $it", 0) }) }
        return listOf(
            refusal("no price", productWith(price = null), "price"),
            refusal("price and sizes", productWith(variants = listOf(variant("p", "P", 100))), "price"),
            refusal("negative price", productWith(price = -1), "price"),
            refusal("price that is too high", productWith(price = 10_000_000), "price"),
            refusal("no name", productWith(name = " "), "name"),
            refusal("repeated size", productWith(price = null, variants = listOf(variant("p", "P", 1), variant("p", "M", 2))), "variants[1].id"),
            refusal("repeated group", productWith(listOf(group(), group())), "groups[1].id"),
            refusal("repeated option", productWith(listOf(group(options = List(2) { option("mel", "Mel", 1) }))), "groups[0].options[1].id"),
            refusal("strange ID", productWith(listOf(group(id = "com espaço"))), "groups[0].id"),
            refusal("minimum above the maximum", productWith(listOf(group(min = 3, allowRepeat = true))), "groups[0].min"),
            refusal("included above the maximum", productWith(listOf(group(includedQuantity = 3))), "groups[0].includedQuantity"),
            refusal("required choice without enough options", productWith(listOf(group(min = 3, max = 3))), "groups[0].min"),
            refusal("group without options", productWith(listOf(group(options = emptyList()))), "groups[0].options"),
            refusal("group without a maximum", productWith(listOf(group(max = 0))), "groups[0].max"),
            refusal("size that changes an unknown group", sizeWith("""{"molhos":{"max":1}}"""), "variants[0].groupOverrides[molhos]"),
            refusal("size with less than what is included", sizeWith("""{"caldas":{"max":1}}"""), "variants[0].groupOverrides[caldas]"),
            refusal("more than 200 options", productWith(drinks), "groups"),
            refusal("more than 20 groups", productWith(List(21) { group("g$it") }), "groups"),
            refusal("photo that does not exist", simpleProduct(imageId = "${UUID.randomUUID()}"), "imageId"),
        )
    }

    @Test
    fun `an empty place in a list is refused`() {
        listOf(""""variants":[null],"groups":[]""", """"variants":[],"groups":[null]""").forEach { lists ->
            postProduct(category, """{"name":"Panqueca","price":100,$lists}""").expectStatus().isBadRequest
        }
    }

    @Test
    fun `the photo of another store is refused like one that does not exist`() {
        val (otherStore, otherOwner) = openOtherStore()
        val foreign = uploadImage(otherStore, otherOwner).id

        val answers = listOf(foreign, "${UUID.randomUUID()}").map { postProduct(category, simpleProduct(imageId = it)).json(expectedStatus = 400) }

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"product.imageId"}]"""), answers[0]["errors"])
        assertEquals(answers[0], answers[1])
        assertEquals(listOf("Panquecas: "), outline())
    }

    @Test
    fun `the category of another store is refused like one that does not exist`() {
        val (otherStore, otherOwner) = openOtherStore()
        val foreign = createCategory("Pastéis", otherStore, otherOwner)

        val answers = listOf(foreign, "${UUID.randomUUID()}").map { postProduct(it, simpleProduct()).json(expectedStatus = 400) }

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"categoryId"}]"""), answers[0]["errors"])
        assertEquals(answers[0], answers[1])
        assertEquals(listOf("Pastéis: "), outline(menu(otherStore, otherOwner)))
    }

    @Test
    fun `a store has up to 250 products, also when they are created at the same time`() {
        repeat(248) { menuProducts.createProduct(StoreId(UUID.fromString(store)), category, ProductChange("Panqueca $it", price = Money(1500))) }

        val statuses = atTheSameTime(6) { postProduct(category, simpleProduct("Extra $it")).status() }

        assertEquals(List(2) { 201 } + List(4) { 422 }, statuses.sorted())
        assertEquals("MENU_LIMIT_REACHED", postProduct(category, simpleProduct()).code(expectedStatus = 422))
        assertEquals(250, menu()["categories"][0]["products"].size())
    }

    private fun sizeWith(groupOverrides: String) =
        productWith(listOf(group(includedQuantity = 2)), listOf(variant("p", "P", 100, groupOverrides)), price = null)

    private fun refusal(name: String, product: String, field: String) = dynamicTest(name) {
        val problem: JsonNode = postProduct(category, product).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"product.$field"}]"""), problem["errors"])
        assertEquals(listOf("Panquecas: "), outline())
    }
}
