package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.errorScreen
import io.github.velosobr.menulabs.bff.storefront.page.components.storeNotice
import io.github.velosobr.menulabs.shared.Money
import kotlinx.html.BODY
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.TextNode
import org.jsoup.select.NodeVisitor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpStatus
import tools.jackson.databind.json.JsonMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

private const val ADDRESS = "Rua das Palmeiras, 100, Centro"

class StorefrontTextsTest {

    private val renderer = PageRenderer(StorefrontAssets(ClassPathResource("storefront/manifest.json"), JsonMapper()), OtherLanguage)

    @Test
    fun `another language changes every text of the interface and none of the store`() {
        val store = storeWithPhotos.store.profile
        val now = sampleNow.atZone(ZoneId.of(store.timeZone))
        val storePage = render { storePage(store, storeWithPhotos.menu, now, it) }
        val closedPage = render { storePage(store, storeThatOpensToday.menu.copy(sections = storeWithPhotos.menu.sections), now, it) }
        val pausedPage = render { storePage(store, pausedStore.menu, now, it) }
        val emptyPage = render { storePage(store, emptyMenu, now, it) }
        val checkoutPage = render { checkoutPage(storeWithPhotos.store, storeWithPhotos.menu, "{}", now, it) }
        val neighborhoodPage = render { checkoutPage(storeByNeighborhood.store, storeByNeighborhood.menu, "{}", now, it) }
        val productPage = render { productPage(pausedStore.store, cup.copy(product = cup.product.copy(available = false)), "{}", it) { storeNotice(storeThatOpensToday.menu, now, it) } }
        val cartPage = render { cartPage(store, storeThatOpensToday.menu, "{}", now, it) }
        val errorPage = render { errorScreen(Icon.STORE, OtherLanguage.pageFailed, it, canTryAgain = true) }

        val products = storeWithPhotos.menu.sections.flatMap { it.products }
        val storeTexts = storeWithPhotos.menu.sections.map { it.name } + store.name + products.flatMap { listOfNotNull(it.name, it.description, it.allergens) } +
            listOf(ADDRESS, "${store.name}, ~until 00:00", "Marmita da Lu", "ML", "Jardim", "Centro") + pausedStore.store.profile.name + textsOf(cup) +
            pausedStore.menu.sections.filter { it.products.isNotEmpty() }.flatMap { section -> section.products.flatMap { listOfNotNull(it.name, it.description, it.allergens) } + section.name }
        val texts = textsOf(storePage) + textsOf(closedPage) + textsOf(pausedPage) + textsOf(emptyPage) + textsOf(checkoutPage) + textsOf(neighborhoodPage) + textsOf(productPage) + textsOf(cartPage) + textsOf(errorPage)

        assertEquals("en-US", storePage.selectFirst("html")?.attr("lang"))
        assertTrue(texts.containsAll(storeTexts))
        assertEquals(emptyList<String>(), texts.filterNot { it in storeTexts || it.startsWith("~") || it.startsWith("R$") || it.startsWith("+ R$") || it.replace(Regex("\\{\\w+}"), "").none(Char::isLetter) || it.startsWith(". ~") })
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

    private fun textsOf(details: MenuProduct): List<String> = with(details.product) {
        listOfNotNull(name, details.description, details.allergens) + variants.map { it.name } + groups.flatMap { group -> group.options.map { it.name } + group.name }
    }

    private fun textsOf(page: Document): List<String> {
        val texts = page.select("[aria-label]").eachAttr("aria-label") + page.select("[title]").eachAttr("title") +
            page.select("[alt]").eachAttr("alt")
        val visible = buildList {
            page.traverse(NodeVisitor { node, _ -> if (node is TextNode) add(node.wholeText.trim()) })
        }
        return (texts + visible).filter { it.isNotBlank() }
    }
}

private object OtherLanguage : StorefrontTexts {
    override val locale: Locale = Locale.US
    override val skipToMenu = "~skip"
    override val categories = "~categories"
    override val madeWithMenuLabs = "~credit"
    override val storeNotFound = ErrorTexts("~not found", "~check")
    override val pageFailed = ErrorTexts("~failed", "~later")
    override val tryAgain = "~again"
    override val store = OtherStoreTexts
    override val checkout = CheckoutTexts(
        "~title", "~back", "~pick up at", "~customer", "~name", "~name missing", "~phone", "~phone hint", "~phone invalid", "~remember", ErrorTexts("~remembered", "~check them"), "~forget", "~how", "~delivery", "~address", "~neighborhood", "~choose",
        "~no neighborhood", "~fee {fee}", "~street", "~no street", "~number", "~no number", "~complement", "~reference", "~payment",
        PaymentMethod.entries.associateWith { PaymentText("~$it", "~about $it", "~$it at home", "~$it at the store") },
        "~change for", "~change {change}", "~at least {total}", "~fix one", "~fix {count}",
        "~summary", "~subtotal", "~pickup", "~free", "~total", "~send", ErrorTexts("~scripts", "~needed"),
        ErrorTexts("~lost note", "~{names}"), "~review", DialogTexts("~already", "~talk to them", "~no", "~another"), ErrorTexts("~no payment", "~yet"), ErrorTexts("~not in {name}", "~choose another or pick up"), ErrorTexts("~not in {name}", "~choose another"), "~not there", "~pick up",
        DialogTexts("~now {total}", "~{reason}", "~review", "~send {total}"), ChangeTexts("~{names} up", "~{names} down", "~{names} ended", "~{names} ended", "~fee", "~many"),
        DialogTexts("~closed", "~kept", "~menu", "~keep"), DialogTexts("~paused", "~kept", "~menu", "~keep"), ErrorTexts("~one minute", "~wait"), ErrorTexts("~{minutes}", "~wait"),
        ErrorTexts("~offline", "~unknown"), ErrorTexts("~unconfirmed", "~unknown"), ErrorTexts("~refused", "~check"), "~received",
        "~soon", "~sent home", "~order",
    )

    override val product = ProductTexts("~size", "~required", ErrorTexts("~ended", "~choose another"), "~see menu", ErrorTexts("~lost", "~the rest stays"), "~removed", "~understood", "~note", "~example", "~quantity", "~add", "~save", ErrorTexts("~not kept", "~another browser"), ErrorTexts("~scripts", "~needed"))

    override val cart = CartTexts(
        "~open", "~your order", ErrorTexts("~nothing yet", "~choose one"), "~note {note}", "~edit {name}", "~remove {name}", "~removed {name}", "~undo", "~add more", "~delivery",
        ErrorTexts("~missing {missing}", "~the minimum is {minimum}"), ErrorTexts("~missing", "~no pickup"), ErrorTexts("~too many", "~remove {excess}"), "~ended", ErrorTexts("~one ended", "~{names}"), ErrorTexts("~many ended", "~{names}"),
        "~choice", ErrorTexts("~choices", "~{names}"), "~lost note", "~before {before}", ErrorTexts("~up", "~{names}"), ErrorTexts("~down", "~{names}"), ErrorTexts("~prices", "~updated"), "~closed", ErrorTexts("~paused", "~later"), "~kept", "~go on", "~when open", "~when back",
        ErrorTexts("~scripts", "~needed"),
    )

    override fun choose(product: String) = "~choose $product"

    override fun ruleOf(minimum: Int, maximum: Int, included: Int) = "~from $minimum to $maximum, $included free"

    override fun forSize(size: String) = "~for $size"

    override fun ofMaximum(maximum: Int) = "~of $maximum"

    override fun chooseMore(minimum: Int, maximum: Int) = "~choose $minimum"

    override fun tooMany(maximum: Int) = "~more than $maximum, remove"

    override fun add(option: String) = "~add $option"

    override fun increase(what: String) = "~increase $what"

    override fun decrease(what: String) = "~decrease $what"
}

private object OtherStoreTexts : StoreTexts {
    override val invitation = "~invitation"
    override val open = "~open"
    override val closed = "~closed"
    override val paused = "~paused"
    override val closedWithoutOpening = "~closed now"
    override val orderWhenOpen = "~order later"
    override val pausedNotice = ErrorTexts("~paused now", "~wait")
    override val freeDelivery = "~free"
    override val onlyPickup = "~pickup"
    override val soldOut = "~sold out"
    override val emptyMenu = ErrorTexts("~empty", "~soon")

    override fun openUntil(time: LocalTime) = "~until $time"

    override fun opensAt(opening: LocalDateTime, today: LocalDate) = "~opens $opening"

    override fun delivery(fee: String) = "~delivery $fee"

    override fun deliveryFrom(fee: String) = "~delivery from $fee"

    override fun minimumOrder(value: String) = "~minimum $value"

    override fun priceFrom(value: String) = "~from $value"
}
