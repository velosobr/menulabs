package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

private const val PRODUCT = "/roxo-gelado/products/acai-no-copo"

class ProductPageTest : BffTest() {

    @Test
    fun `the page arrives with the options, their prices and the price of the first size`() {
        val page = open(PRODUCT)

        assertEquals("Açaí no copo", page.title())
        assertEquals("Açaí no copo", page.select("h1").text())
        assertEquals("Roxo Gelado", page.select(".topbar .title").text())
        assertEquals("/roxo-gelado", page.select(".topbar a").attr("href"))
        assertEquals(listOf("Tamanho", "Acompanhamentos"), page.select("legend").eachText())
        assertEquals(listOf("Escolha 1", "Até 6. Os 3 mais caros são por nossa conta."), page.select(".rule").eachText())
        assertEquals(
            listOf(
                "300 ml R$ 16,00", "500 ml R$ 20,00", "700 ml R$ 26,00",
                "Granola + R$ 2,00", "Banana + R$ 2,00", "Morango + R$ 3,00", "Creme de avelã + R$ 5,00", "Leite em pó + R$ 2,00",
            ),
            page.select(".option").eachText().map { it.replace('\u00a0', ' ') },
        )
        assertEquals(listOf("small"), page.select("input[checked]").eachAttr("value"))
        assertEquals("0 de 6", page.select(".tag").text())
        assertEquals("Total R$ 16,00", page.select(".total").text().replace('\u00a0', ' '))
    }

    @Test
    fun `text of the store never becomes markup`() {
        val page = open("/hostil/products/hostil")

        assertEquals(HOSTILE_TEXT, page.title())
        listOf("h1", ".topbar .title", ".description", "legend", ".option span").forEach {
            assertEquals(HOSTILE_TEXT, page.selectFirst(it)?.wholeText(), it)
        }
        assertEquals("group-$HOSTILE_TEXT", page.selectFirst("input[type=checkbox]")?.attr("name"))
        assertTrue(checkNotNull(page.selectFirst("form")).attr("data-product").contains("document.title"))
        assertEquals(1, page.select("script").size)
        assertEquals(0, page.select("img").size)
    }

    @ParameterizedTest
    @ValueSource(strings = ["/roxo-gelado/products/unknown", "/loja-que-mudou/products/acai-no-copo", "/marmita-da-lu/products/acai-no-copo"])
    fun `a store or a product that does not exist has no page`(address: String) {
        assertEquals("Não achamos esta loja", open(address, expectedStatus = 404).select("h1").text())
    }

    private fun open(address: String, expectedStatus: Int = 200): Document {
        val html = client.get().uri(address).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
