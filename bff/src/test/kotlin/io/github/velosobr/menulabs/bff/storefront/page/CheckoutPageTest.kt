package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper

class CheckoutPageTest : BffTest() {

    @Test
    fun `the page arrives with the brand, the way back and where to pick it up, and no item or total before the script`() {
        val page = open("forno-da-vila")

        assertEquals("Finalizar pedido", page.title())
        assertEquals("/forno-da-vila/cart", page.select(".topbar a").attr("href"))
        assertEquals("Rua das Palmeiras, 100, Centro Forno da Vila, aberto até 0h", page.select("#pickup .icon-line").text())
        assertEquals("", page.select("#order-items, #order-sum, .send .price, #sent-items, #sent-sum, #order-number").text().trim())
        assertTrue(page.select("#order, #empty-cart, #confirmation").all { it.hasAttr("hidden") })
        assertTrue(checkNotNull(page.selectFirst("style")).data().contains("--store-color:#F2B01E;"))
    }

    @Test
    fun `a store that is not open does not say until when`() {
        assertEquals("Rua das Palmeiras, 100, Centro Roxo Gelado", open("roxo-gelado").select("#pickup .icon-line").text())
    }

    @Test
    fun `the browser receives the same menu as the cart`() {
        fun menuOf(address: String) = JsonMapper().readTree(openAddress(address).select("#cart-data").attr("data-menu"))

        assertEquals(menuOf("/brasa-27/cart"), menuOf("/brasa-27/checkout"))
    }

    @Test
    fun `the form knows its store and never puts the customer in the address`() {
        val form = checkNotNull(open("forno-da-vila").selectFirst("form"))

        assertEquals("/api/storefront/stores/forno-da-vila/orders", form.attr("action"))
        assertEquals("post", form.attr("method"))
        assertEquals("forno-da-vila", form.attr("data-store"))
        assertEquals("/forno-da-vila/cart", form.attr("data-cart"))
        assertEquals(
            listOf("fulfillment", "fulfillment", "neighborhood", "street", "number", "complement", "reference", "name", "phone", "remember", "payment", "payment", "payment", "change"),
            form.select("input").eachAttr("name"),
        )
    }

    @Test
    fun `nobody is remembered without asking`() {
        val page = open("forno-da-vila")

        assertEquals(false, page.select("#remember").hasAttr("checked"))
        assertTrue(page.select("#remembered").hasAttr("hidden"))
    }

    @Test
    fun `a store with both ways starts with the delivery, and one with a single way has nothing to choose`() {
        val both = open("forno-da-vila")
        assertEquals(listOf("DELIVERY", "PICKUP"), both.select("[name=fulfillment]").eachAttr("value"))
        assertEquals("DELIVERY", both.select("[name=fulfillment][checked]").attr("value"))
        assertEquals(listOf("pickup"), both.select("#address, #pickup").filter { it.hasAttr("hidden") }.map { it.id() })

        val pickup = open("sabor-da-serra")
        assertEquals("PICKUP", pickup.select("input[type=hidden][name=fulfillment]").attr("value"))
        assertEquals(listOf("pickup"), pickup.select("#address, #pickup").map { it.id() })
        assertEquals(false, pickup.select("#pickup").hasAttr("hidden"))
        assertEquals("DELIVERY", open("forno-da-vila-so-entrega").select("input[type=hidden][name=fulfillment]").attr("value"))
    }

    @Test
    fun `the neighborhood comes from the list of the store, or is typed when the fee is the same for all`() {
        val list = open("marmita-da-lu-aberta").select("select#neighborhood option")
        assertEquals(listOf("", "jardim", "centro"), list.eachAttr("value"))
        assertEquals(listOf("Escolha o bairro", "Jardim", "Centro"), list.eachText())
        assertEquals("80", open("forno-da-vila").select("input#neighborhood").attr("maxlength"))
    }

    @Test
    fun `only what the store accepts can pay, and the first one is chosen`() {
        assertEquals(listOf("PIX", "CASH", "CARD"), open("forno-da-vila").select("[name=payment]").eachAttr("value"))
        val page = open("sabor-da-serra")
        assertEquals(listOf("CASH", "CARD"), page.select("[name=payment]").eachAttr("value"))
        assertEquals("CASH", page.select("[name=payment][checked]").attr("value"))
        assertEquals(0, open("sushi-do-porto").select("[name=payment], #change").size)
    }

    @Test
    fun `nothing can be sent before the script is ready`() {
        val page = open("forno-da-vila")

        assertEquals(3, page.select("button[type=submit]").size)
        assertEquals(0, page.select("#order [type=submit]:not([disabled])").size)
    }

    @Test
    fun `failures wait hidden`() {
        val page = open("forno-da-vila")

        assertEquals(listOf("offline", "unconfirmed", "refused"), page.select("[data-failure][hidden]").eachAttr("data-failure"))
        assertEquals(6, page.select(".field .error[hidden]").size)
    }

    @Test
    fun `the dialog of a closed store says when it opens, if it knows`() {
        fun dialogOf(slug: String) = open(slug).select("#closed-dialog-template p").text()

        assertEquals("Abre hoje às 18h. Seu pedido fica guardado neste aparelho, e você envia quando ela abrir.", dialogOf("brasa-27-fechada"))
        listOf("hostil", "brasa-27").forEach { assertEquals("Seu pedido fica guardado neste aparelho, e você envia quando ela abrir.", dialogOf(it), it) }
    }

    @Test
    fun `only a store with pickup offers it when a neighborhood leaves`() {
        assertEquals("Retirar na loja", open("marmita-da-lu-aberta").select("#gone-template button").text())
        assertEquals("Sem entrega em {name} Escolha outro bairro.", open("forno-da-vila-so-entrega").select("#gone-template").text())
    }

    /** `refresh.ts` changes a part whose children it can tell apart, and replaces any other one, with what was typed. */
    @Test
    fun `each part of the form can be told apart, so that a change never replaces what the customer typed`() {
        listOf("marmita-da-lu-aberta", "forno-da-vila", "sabor-da-serra").forEach { slug ->
            open(slug).select("#order, #order div, #order section, #order fieldset").forEach { part ->
                val keys = part.children().map { it.id().ifEmpty { it.attr("href").ifEmpty { it.tagName() } } }
                assertEquals(keys.distinct(), keys, "$slug ${part.cssSelector()}")
            }
        }
    }

    @Test
    fun `text of the store never becomes markup`() {
        val page = open("hostil")

        assertEquals(HOSTILE_TEXT, page.selectFirst(".brand-bar .title")?.wholeText())
        assertEquals(1, page.select("script").size)
        assertEquals(0, page.select("img").size)
    }

    @Test
    fun `a store that sells nothing leads to its menu, and one that does not exist has no checkout`() {
        assertEquals("/sushi-do-porto", open("sushi-do-porto").select("#empty-cart a").attr("href"))
        assertEquals("Não achamos esta loja", open("loja-que-mudou", expectedStatus = 404).select("h1").text())
    }

    private fun open(slug: String, expectedStatus: Int = 200) = openAddress("/$slug/checkout", expectedStatus)

    private fun openAddress(address: String, expectedStatus: Int = 200): Document {
        val html = client.get().uri(address).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
