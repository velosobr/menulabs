package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.media.UnusedImageRemoval
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.time.Duration
import java.time.Instant
import java.util.UUID

class ProductEditTest : CatalogTest() {

    @Autowired
    private lateinit var unusedImageRemoval: UnusedImageRemoval

    private lateinit var category: String

    @BeforeEach
    fun createCategory() {
        category = createCategory("Panquecas")
    }

    @Test
    fun `the owner replaces a product`() {
        val product = createProduct(category, productWith(listOf(group()), listOf(variant("p", "P", 1500)), price = null, featured = true))

        val changed = edit(product.id, version = 1, simpleProduct("Panqueca simples", price = 900)).json(expectedStatus = 200)

        val expected = """
            {"id":"${product.id}","version":2,"name":"Panqueca simples","description":null,"allergens":null,"image":null,"featured":false,
             "available":true,"price":900,"variants":[],"groups":[]}
        """
        assertEquals(parse(expected), changed)
        assertEquals(listOf(changed), products())
    }

    @Test
    fun `an edit over an old version is refused and changes nothing`() {
        val product = createProduct(category, simpleProduct())
        edit(product.id, version = 1, simpleProduct("Panqueca de queijo")).expectStatus().isOk
        val saved = products()

        val answers = listOf(1, 3).map { edit(product.id, it, simpleProduct("Panqueca de banana")).code(expectedStatus = 409) }

        assertEquals(listOf("EDIT_CONFLICT", "EDIT_CONFLICT"), answers)
        assertEquals(saved, products())
    }

    @Test
    fun `only one of the simultaneous edits is accepted`() {
        val product = createProduct(category, simpleProduct())

        val statuses = atTheSameTime(6) { edit(product.id, version = 1, simpleProduct("Panqueca $it")).status() }

        assertEquals(listOf(200) + List(5) { 409 }, statuses.sorted())
        assertEquals("Panqueca ${statuses.indexOf(200)} 2", products().single().let { "${it["name"].asString()} ${it["version"]}" })
    }

    @Test
    fun `an impossible product changes nothing`() {
        val product = createProduct(category, simpleProduct())

        val problem = edit(product.id, version = 1, productWith(price = null)).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"product.price"}]"""), problem["errors"])
        assertEquals(listOf(product), products())
    }

    @Test
    fun `the product of another store looks like one that does not exist`() {
        val (otherStore, otherOwner) = openOtherStore()
        val foreign = createProduct(createCategory("Pastéis", otherStore, otherOwner), simpleProduct("Pastel"), otherStore, otherOwner)

        val answers = listOf(foreign.id, "${UUID.randomUUID()}").map { id ->
            listOf(
                edit(id, version = 1, simpleProduct()).json(expectedStatus = 404),
                manage(HttpMethod.DELETE, "products/$id").json(expectedStatus = 404),
            )
        }

        assertEquals(answers[0], answers[1])
        assertEquals(listOf(foreign), menu(otherStore, otherOwner)["categories"][0]["products"].values().toList())
    }

    @Test
    fun `changing a group leaves the same group of another product as it was`() {
        val first = createProduct(category, productWith(listOf(group())))
        val second = createProduct(category, productWith(listOf(group())))

        edit(first.id, version = 1, productWith(listOf(group(options = listOf(option("mel", "Mel", 900)))))).expectStatus().isOk

        assertEquals(second, products()[1])
    }

    @Test
    fun `photos that were replaced or deleted are removed after a day, and the ones in use stay`() {
        val (replaced, deleted, used) = List(3) { uploadImage(store, owner).id }
        val pancake = createProduct(category, simpleProduct(imageId = replaced))
        val soup = createProduct(category, simpleProduct(imageId = deleted))
        edit(pancake.id, version = 1, simpleProduct(imageId = used)).expectStatus().isOk
        manage(HttpMethod.DELETE, "products/${soup.id}").expectStatus().isNoContent

        unusedImageRemoval.removeUnusedImages(Instant.now() + Duration.ofHours(25))

        val statuses = listOf(replaced, deleted, used).map { send(HttpMethod.GET, "/images/$it/320.webp", accessToken = null).status() }
        assertEquals(listOf(404, 404, 200), statuses)
        assertEquals(listOf(used), products().map { it["image"].id })
    }

    @Test
    fun `a sold out product stays sold out after an edit that was already open`() {
        val product = createProduct(category, productWith(listOf(group()), listOf(variant("p", "P", 1500), variant("g", "G", 2500)), price = null))
        val targets = listOf("", ""","variantId":"p"""", ""","groupId":"caldas","optionId":"mel"""").joinToString { """{"productId":"${product.id}"$it}""" }
        manage(HttpMethod.PUT, "menu/availability", """{"targets":[$targets],"available":false}""").expectStatus().isNoContent
        val newOptions = listOf(option("mel", "Mel de laranjeira", 250), option("doce-de-leite", "Doce de leite", 300), option("geleia", "Geleia", 200))
        val newSizes = listOf(variant("p", "Pequena", 1600), variant("g", "Grande", 2500), variant("m", "Média", 2000))

        val changed = edit(product.id, version = 1, productWith(listOf(group(options = newOptions)), newSizes, price = null)).json(expectedStatus = 200)

        assertEquals(false, changed["available"].asBoolean())
        assertEquals(listOf(false, true, true), changed["variants"].values().map { it["available"].asBoolean() })
        assertEquals(listOf(false, true, true), changed["groups"][0]["options"].values().map { it["available"].asBoolean() })
    }

    @Test
    fun `simultaneous highlights are all accepted, and only one stays`() {
        val ids = List(6) { createProduct(category, simpleProduct("Panqueca $it")).id }

        val statuses = atTheSameTime(ids.size) { edit(ids[it], version = 1, simpleProduct("Panqueca $it", featured = true)).status() }

        assertEquals(List(6) { 200 }, statuses)
        val (featured, others) = products().partition { it["featured"].asBoolean() }
        assertEquals(listOf(2), featured.map { it["version"].asInt() })
        assertEquals(List(5) { 3 }, others.map { it["version"].asInt() })
    }

    @Test
    fun `an editor open on the old highlight does not take it back`() {
        val old = createProduct(category, simpleProduct("Panqueca de queijo", featured = true))
        val new = createProduct(category, simpleProduct("Panqueca de banana"))
        edit(new.id, version = 1, simpleProduct("Panqueca de banana", featured = true)).expectStatus().isOk

        assertEquals("EDIT_CONFLICT", edit(old.id, version = 1, simpleProduct("Panqueca de queijo", featured = true)).code(expectedStatus = 409))

        assertEquals(listOf(false, true), products().map { it["featured"].asBoolean() })
    }

    @Test
    fun `editing the highlight keeps it`() {
        val product = createProduct(category, simpleProduct(featured = true))

        val changed = edit(product.id, version = 1, simpleProduct(price = 2000, featured = true)).json(expectedStatus = 200)

        assertEquals("true 2", "${changed["featured"]} ${changed["version"]}")
    }

    private fun products(): List<JsonNode> = menu()["categories"][0]["products"].values().toList()

    private fun edit(productId: String, version: Int, product: String): RestTestClient.ResponseSpec =
        manage(HttpMethod.PUT, "products/$productId", """{"version":$version,"product":$product}""")
}
