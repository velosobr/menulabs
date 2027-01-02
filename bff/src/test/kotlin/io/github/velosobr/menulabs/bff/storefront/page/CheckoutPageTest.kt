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
        assertEquals("Rua das Palmeiras, 100, Centro Forno da Vila, aberto até 0h", page.select("#checkout .icon-line").first()?.text())
        assertEquals("", page.select("#order-items, #order-sum, .send .price, #sent-items, #sent-sum, #order-number").text().trim())
        assertTrue(page.select("#order, #empty-cart, #confirmation").all { it.hasAttr("hidden") })
        assertTrue(checkNotNull(page.selectFirst("style")).data().contains("--store-color:#F2B01E;"))
    }

    @Test
    fun `a store that is not open does not say until when`() {
        assertEquals("Rua das Palmeiras, 100, Centro Roxo Gelado", open("roxo-gelado").select("#checkout .icon-line").first()?.text())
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
        assertEquals(listOf("name", "phone"), form.select("input").eachAttr("name"))
    }

    @Test
    fun `nothing can be sent before the script is ready`() {
        val page = open("forno-da-vila")

        assertEquals(3, page.select("button[type=submit]").size)
        assertEquals(0, page.select("button:not([disabled])").size)
    }

    @Test
    fun `failures wait hidden`() {
        val page = open("forno-da-vila")

        assertEquals(listOf("offline", "unconfirmed", "refused"), page.select("[data-failure][hidden]").eachAttr("data-failure"))
        assertEquals(2, page.select(".field .error[hidden]").size)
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
