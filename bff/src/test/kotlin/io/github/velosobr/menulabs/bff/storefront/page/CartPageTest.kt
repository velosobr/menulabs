package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

class CartPageTest : BffTest() {

    @Test
    fun `the page arrives with the brand and the way back, and shows no item, total or empty cart before the script`() {
        val page = open("/forno-da-vila/cart")

        assertEquals("Seu pedido", page.title())
        assertEquals("Seu pedido", page.select("h1").text())
        assertEquals(setOf("/forno-da-vila"), page.select(".topbar a, #empty-cart a, .more").eachAttr("href").toSet())
        assertTrue(page.select("#empty-cart, #cart").all { it.hasAttr("hidden") })
        assertEquals("", page.select("#lines, #sum, #notices, #send .price").text().trim())
        assertTrue(page.select("#send button").hasAttr("disabled"))
    }

    @Test
    fun `the browser receives the current name, photo and price of every product, and the rules of the delivery`() {
        val menu = menuOf(open("/forno-da-vila/cart"))

        assertEquals(listOf("Marguerita", "Quatro queijos", pizza.name, "Água"), menu["products"].values().map { it["name"].asString() })
        assertEquals(4200, menu["products"][0]["product"]["price"].asInt())
        assertEquals("$SAMPLE_IMAGES_URL/marguerita-320.svg 320w", menu["products"][0]["photo"]["srcset"].asString())
        assertTrue(menu["products"][3]["photo"].isNull)
        assertEquals("Média, 6 fatias", menu["products"][2]["variants"]["media"].asString())
        assertEquals("Quatro queijos", menu["products"][2]["options"]["sabores queijos"].asString())
        assertEquals("""{"delivery":{"mode":"FIXED","fee":500},"pickupEnabled":true,"minimumOrder":2000,"paymentMethods":["PIX","CASH","CARD"]}""", menu["settings"].toString())
        assertTrue(menu["open"].asBoolean())
    }

    @Test
    fun `the fee follows the store`() {
        assertEquals(
            """{"mode":"BY_NEIGHBORHOOD","areas":[{"id":"jardim","fee":700},{"id":"centro","fee":400}]}""",
            menuOf(open("/marmita-da-lu/cart"))["settings"]["delivery"].toString(),
        )
        assertEquals("Subtotal {subtotal} Entrega A partir de {fee} Total A partir de {total}", open("/marmita-da-lu/cart").select("#sum-template").text())
        assertEquals("Faltam {missing} para a entrega O mínimo é {minimum} em produtos.", open("/forno-da-vila-so-entrega/cart").select("#minimum-template").text())
        val pickup = open("/sabor-da-serra/cart")
        assertTrue(menuOf(pickup)["settings"]["delivery"].isNull)
        assertEquals("Subtotal {subtotal} Retirada Grátis Total {total}", pickup.select("#sum-template").text())
        assertEquals("Subtotal {subtotal} Entrega {fee} Total {total}", open("/forno-da-vila/cart").select("#sum-template").text())
    }

    @Test
    fun `a closed or paused store does not take the order, and the button says so`() {
        mapOf("/brasa-27-fechada/cart" to "Envio quando abrir", "/roxo-gelado/cart" to "Envio quando a loja voltar").forEach { (address, label) ->
            val page = open(address)
            assertEquals(false, menuOf(page)["open"].asBoolean(), address)
            assertEquals(label, page.select("#send button").text(), address)
        }
        assertEquals("Continuar", open("/brasa-27/cart").select("#send button").text())
    }

    @Test
    fun `a closed store says when it opens, and that the order stays on the device`() {
        assertEquals("A loja fechou Abre hoje às 18h. Seu pedido fica guardado neste aparelho.", open("/brasa-27-fechada/cart").select("#store-notice").text())
        assertEquals("A loja fechou Seu pedido fica guardado neste aparelho.", open("/hostil/cart").select("#store-notice").text())
        assertEquals(
            "A loja pausou os pedidos O envio volta quando a loja retomar. Seu pedido fica guardado neste aparelho.",
            open("/roxo-gelado/cart").select("#store-notice").text(),
        )
        assertEquals("", open("/brasa-27/cart").select("#store-notice").text())
    }

    @Test
    fun `text of the store never becomes markup`() {
        val page = open("/hostil/cart")

        assertEquals(HOSTILE_TEXT, menuOf(page)["products"][0]["name"].asString())
        assertEquals(1, page.select("script").size)
        assertEquals(1, page.select("img").size)
        assertEquals(emptyList<String>(), page.allElements.flatMap { it.attributes() }.map { it.key }.filter { it.startsWith("on") })
    }

    @Test
    fun `a store that does not exist has no cart`() {
        assertEquals("Não achamos esta loja", open("/loja-que-mudou/cart", expectedStatus = 404).select("h1").text())
    }

    @Test
    fun `the page of the store has the way to the cart, out of sight until there is something in it`() {
        val bar = open("/forno-da-vila").select("#cart-bar")

        assertTrue(bar.hasAttr("hidden"))
        assertEquals("/forno-da-vila/cart", bar.select("a").attr("href"))
        assertEquals("Ver carrinho", bar.text())
    }

    private fun menuOf(page: Document): JsonNode = JsonMapper().readTree(page.select("#cart-data").attr("data-menu"))

    private fun open(address: String, expectedStatus: Int = 200): Document {
        val html = client.get().uri(address).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
