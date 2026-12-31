package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.shared.GroupOverride
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

private const val PRODUCT = "/sabor-da-serra/products/acai-no-copo"

class ProductPageTest : BffTest() {

    private val texts = PortugueseTexts()

    @Test
    fun `the page arrives with the options, their prices and the price of the first size`() {
        val page = open(PRODUCT)

        assertEquals("Açaí no copo", page.title())
        assertEquals("Açaí no copo", page.select("h1").text())
        assertEquals("Sabor da Serra", page.select(".topbar .title").text())
        assertEquals("/sabor-da-serra", page.select(".topbar a").attr("href"))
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
        listOf("h1", ".topbar .title", ".description", ".allergens span", "legend", ".option span").forEach {
            assertEquals(HOSTILE_TEXT, page.selectFirst(it)?.wholeText(), it)
        }
        assertEquals("group-$HOSTILE_TEXT", page.selectFirst("input[type=checkbox]")?.attr("name"))
        assertTrue(checkNotNull(page.selectFirst("form")).attr("data-product").contains("document.title"))
        assertEquals(1, page.select("script").size)
        assertEquals(0, page.select("img").size)
    }

    @Test
    fun `every product of the menu leads to its own page`() {
        listOf("/brasa-27", "/forno-da-vila", "/marmita-da-lu", "/roxo-gelado-aberta").forEach { store ->
            val cards = open(store).select("article:has(.add)")

            assertTrue(cards.isNotEmpty())
            cards.takeLast(2).forEach { assertEquals(it.select("h3").text(), open(it.select(".add").attr("href")).select("h1").text()) }
        }
    }

    @Test
    fun `the photo and the allergens appear as the store sent them`() {
        val page = open("/brasa-27/products/duplo-bacon")

        assertEquals("Contém glúten, leite e ovo.", page.select(".allergens").text())
        assertEquals("high", page.select(".visual img").attr("fetchpriority"))
        assertEquals(4, page.select(".visual img").attr("srcset").split(", ").size)
    }

    @Test
    fun `a product without a photo, allergens or options leaves no empty space`() {
        val page = open("/marmita-da-lu/products/suco")

        assertEquals(0, page.select(".visual, .allergens, fieldset, .notice.error").size)
        assertEquals("Total R$ 8,00", page.select(".total").text().plain())
    }

    @Test
    fun `the first size that can be ordered starts chosen, and the ones before it are sold out`() {
        val page = open("/marmita-da-lu/products/marmita")

        assertEquals(listOf("media"), page.select("input[checked]").eachAttr("value"))
        assertEquals("Total R$ 22,00", page.select(".total").text().plain())
        assertEquals(listOf("Pequena Esgotado", "Purê de batata Esgotado"), page.select(".sold-out").eachText())
        assertEquals(0, page.select(".sold-out input").size)
    }

    @Test
    fun `a size that requires more options than the available ones is sold out`() {
        val large = lunchBox.product.variants.last().let { it.copy(groupOverrides = mapOf("acompanhamentos" to GroupOverride(min = 5, max = 5))) }
        val product = lunchBox.product.copy(variants = listOf(large) + lunchBox.product.variants.dropLast(1))

        assertEquals("media", product.initialVariant?.id)
        assertEquals(listOf(false, false, true), product.variants.map(product::canBeOrderedIn))
    }

    @Test
    fun `a sold out product says so, offers the menu, and keeps its sizes readable`() {
        val page = open("/roxo-gelado/products/acai-no-copo")

        assertEquals("Este produto acabou", page.select(".notice.error strong").text())
        assertEquals("/roxo-gelado", page.select(".notice a").attr("href"))
        assertEquals(0, page.select(".sold-out").size)
    }

    @Test
    fun `each group says what it asks for`() {
        assertEquals(
            listOf("Escolha 1", "Até 2", "Até 3. O mais caro é por nossa conta."),
            open("/brasa-27/products/duplo-bacon").select(".rule").eachText(),
        )
        assertEquals(listOf("Obrigatório", "0 de 2", "0 de 3"), open("/brasa-27/products/duplo-bacon").select(".group > .tag").eachText())
        assertEquals("Escolha de 2 a 3", open("/marmita-da-lu/products/marmita").select(".rule").last()?.text())
        assertEquals("Escolha 2", texts.ruleOf(2, 2, 0))
        assertEquals("Até 2. Já no preço.", texts.ruleOf(0, 2, 2))
    }

    @Test
    fun `an option without a price is free only next to others that are charged`() {
        val options = open("/forno-da-vila/products/pizza-da-casa").select("[value=sem-recheio], [value=cheddar]").map { it.parent()?.text()?.plain() }

        assertEquals(listOf("Sem recheio Grátis", "Cheddar + R$ 9,00"), options)
        assertEquals(listOf("Ao ponto", "Bem passada"), open("/brasa-27/products/duplo-bacon").select(".option:has([type=radio])").eachText())
    }

    @ParameterizedTest
    @ValueSource(strings = ["/roxo-gelado/products/unknown", "/loja-que-mudou/products/acai-no-copo", "/marmita-da-lu/products/acai-no-copo"])
    fun `a store or a product that does not exist has no page`(address: String) {
        assertEquals("Não achamos esta loja", open(address, expectedStatus = 404).select("h1").text())
    }

    private fun String.plain() = replace('\u00a0', ' ')

    private fun open(address: String, expectedStatus: Int = 200): Document {
        val html = client.get().uri(address).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
