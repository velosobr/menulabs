package io.github.velosobr.menulabs.catalog

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpMethod
import java.util.UUID

class MenuCategoriesTest : CatalogTest() {

    @Test
    fun `a new category goes to the end of the menu`() {
        createCategory("Sopas")
        val answer = manage(HttpMethod.POST, "categories", """{"name":" Bebidas "}""").json(expectedStatus = 201)

        assertEquals(parse("""{"id":${answer["id"]},"name":"Bebidas","products":[]}"""), answer)
        assertEquals(listOf("Sopas: ", "Bebidas: "), outline())
    }

    @Test
    fun `the owner renames and deletes a category`() {
        val soups = createCategory("Sopas")
        val drinks = createCategory("Bebidas")

        manage(HttpMethod.PUT, "categories/$soups", """{"name":"Sopas e caldos"}""").expectStatus().isNoContent
        manage(HttpMethod.DELETE, "categories/$drinks").expectStatus().isNoContent

        assertEquals(listOf("Sopas e caldos: "), outline())
    }

    @Test
    fun `a category with products stays`() {
        val soups = createCategory("Sopas")
        createProduct(soups, simpleProduct())

        assertEquals("CATEGORY_NOT_EMPTY", manage(HttpMethod.DELETE, "categories/$soups").code(expectedStatus = 409))

        assertEquals(listOf("Sopas: Sopa de abóbora"), outline())
    }

    @Test
    fun `deleting a category while products are created leaves no product without one`() {
        val statuses = List(5) {
            val category = createCategory("Sopas $it")
            atTheSameTime(4) { index ->
                if (index == 0) manage(HttpMethod.DELETE, "categories/$category").status() else postProduct(category, simpleProduct()).status()
            }
        }

        assertTrue(statuses.all { it == listOf(204, 400, 400, 400) || it == listOf(409, 201, 201, 201) }) { "$statuses" }
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "Uma categoria com um nome comprido demais para caber no cardápio"])
    fun `an invalid name is refused`(name: String) {
        val problem = manage(HttpMethod.POST, "categories", """{"name":"$name"}""").json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"name"}]"""), problem["errors"])
        assertEquals(emptyList<String>(), outline())
    }

    @Test
    fun `the category of another store looks like one that does not exist`() {
        val (otherStore, otherOwner) = openOtherStore()
        val foreign = createCategory("Pastéis", otherStore, otherOwner)

        val answers = listOf(foreign, "${UUID.randomUUID()}").map { id ->
            listOf(
                manage(HttpMethod.PUT, "categories/$id", """{"name":"Sopas"}""").json(expectedStatus = 404),
                manage(HttpMethod.DELETE, "categories/$id").json(expectedStatus = 404),
            )
        }

        assertEquals(answers[0], answers[1])
        assertEquals(listOf("Pastéis: "), outline(menu(otherStore, otherOwner)))
    }

    @Test
    fun `a store has up to fifty categories, also when they are created at the same time`() {
        repeat(48) { createCategory("Categoria $it") }

        val statuses = atTheSameTime(6) { manage(HttpMethod.POST, "categories", """{"name":"Extra $it"}""").status() }

        assertEquals(List(2) { 201 } + List(4) { 422 }, statuses.sorted())
        assertEquals("MENU_LIMIT_REACHED", manage(HttpMethod.POST, "categories", """{"name":"Extra"}""").code(expectedStatus = 422))
        assertEquals(50, menu()["categories"].size())
    }
}
