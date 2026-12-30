package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.otherSampleStore
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class CheckoutPageTest : BffTest() {

    @Test
    fun `the page arrives with the item, the total and where to pick it up`() {
        val page = open("marmita-da-lu")

        assertEquals("Finalizar pedido", page.title())
        assertEquals("/marmita-da-lu", page.select(".topbar a").attr("href"))
        assertEquals("Rua das Palmeiras, 100, Centro Marmita da Lu", page.select("#checkout .icon-line").first()?.text())
        assertEquals(listOf("1 Tigela da casa"), page.select("#checkout .order-items span").eachText())
        assertEquals("Total R$ 24,00", page.select("#checkout .total").text().replace('\u00a0', ' '))
        assertEquals("Enviar pedido R$ 24,00", page.select(".send button").text().replace('\u00a0', ' '))
        assertTrue(checkNotNull(page.selectFirst("style")).data().contains("--store-color:#1F7A3D;"))
    }

    @Test
    fun `the form carries what the order needs and never puts the customer in the address`() {
        val form = checkNotNull(open("marmita-da-lu").selectFirst("form"))

        assertEquals("/api/storefront/stores/marmita-da-lu/orders", form.attr("action"))
        assertEquals("post", form.attr("method"))
        assertEquals("tigela", form.attr("data-product-id"))
        assertEquals("2400", form.attr("data-total"))
        assertEquals(listOf("name", "phone"), form.select("input").eachAttr("name"))
    }

    @Test
    fun `nothing can be sent before the script is ready`() {
        val page = open("marmita-da-lu")

        assertEquals(3, page.select("button[type=submit]").size)
        assertEquals(0, page.select("button:not([disabled])").size)
    }

    @Test
    fun `failures and the confirmation wait hidden`() {
        val page = open("marmita-da-lu")

        assertEquals(listOf("offline", "unconfirmed", "refused"), page.select("[data-failure][hidden]").eachAttr("data-failure"))
        assertEquals(2, page.select(".field .error[hidden]").size)
        assertTrue(checkNotNull(page.selectFirst("#confirmation")).hasAttr("hidden"))
        assertEquals("", page.select("#order-number").text())
    }

    @Test
    fun `text of the store never becomes markup`() {
        val page = open("hostil")

        assertEquals(HOSTILE_TEXT, page.selectFirst("form")?.attr("data-product-id"))
        assertEquals("1 $HOSTILE_TEXT", page.selectFirst(".order-items span")?.wholeText())
        assertEquals(HOSTILE_TEXT, page.selectFirst(".brand-bar .title")?.wholeText())
        assertEquals(1, page.select("script").size)
        assertEquals(0, page.select("img").size)
    }

    @ParameterizedTest
    @ValueSource(strings = ["loja-que-mudou", "sushi-do-porto"])
    fun `a store that does not exist or sells nothing has no checkout`(slug: String) {
        assertEquals("sushi-do-porto", otherSampleStore.profile.slug)
        assertEquals("Não achamos esta loja", open(slug, expectedStatus = 404).select("h1").text())
    }

    private fun open(slug: String, expectedStatus: Int = 200): Document {
        val html = client.get().uri("/$slug/checkout").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
