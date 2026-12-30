package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.errorScreen
import io.github.velosobr.menulabs.shared.Money
import kotlinx.html.BODY
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.TextNode
import org.jsoup.select.NodeVisitor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpStatus
import tools.jackson.databind.json.JsonMapper
import java.util.Locale

class StorefrontTextsTest {

    private val renderer = PageRenderer(StorefrontAssets(ClassPathResource("storefront/manifest.json"), JsonMapper()), OtherLanguage)

    @Test
    fun `another language changes every text of the interface`() {
        val errorPage = render { errorScreen(Icon.STORE, OtherLanguage.pageFailed, it, canTryAgain = true) }

        assertEquals("en-US", errorPage.selectFirst("html")?.attr("lang"))
        assertEquals(listOf("~title", "~failed", "~later", "~again"), textsOf(errorPage))
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "124890 | BRL | pt-BR | R$ 1.248,90",
            "0      | BRL | pt-BR | R$ 0,00",
            "1500   | JPY | pt-BR | JP¥ 1.500",
            "1500   | BRL | en-US | R$15.00",
        ],
    )
    fun `the price follows the currency of the store and the language of the page`(
        minorUnits: Long,
        currency: String,
        language: String,
        expected: String,
    ) {
        assertEquals(expected, Money(minorUnits).format(currency, Locale.forLanguageTag(language)).replace('\u00a0', ' '))
    }

    private fun render(content: BODY.(PageContext) -> Unit): Document =
        Jsoup.parse(checkNotNull(renderer.render(HttpStatus.OK, "~title", content = content).body))

    private fun textsOf(page: Document): List<String> {
        val texts = page.select("[aria-label]").eachAttr("aria-label") + page.select("[title]").eachAttr("title") +
            page.select("[alt]").eachAttr("alt")
        val visible = buildList {
            page.traverse(NodeVisitor { node, _ -> if (node is TextNode) add(node.wholeText) })
        }
        return (texts + visible).filter { it.isNotBlank() }
    }
}

private object OtherLanguage : StorefrontTexts {
    override val locale: Locale = Locale.US
    override val storeNotFound = ErrorTexts("~not found", "~check")
    override val pageFailed = ErrorTexts("~failed", "~later")
    override val tryAgain = "~again"
}
