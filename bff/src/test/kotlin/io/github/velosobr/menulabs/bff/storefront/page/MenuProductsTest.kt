package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.shared.GroupOverride
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MenuProductsTest {

    private val photo = image("photo", 320 to 240)
    private val burger = MenuProduct("burger", "Hambúrguer", null, Money(3000), photo)
    private val special = burger.copy(product = burger.product.copy(id = "special", name = "Especial"), isFeatured = true)

    @Test
    fun `the product chosen by the store comes first, with the large photo`() {
        val page = pageWith(burger, special)

        assertEquals(listOf("Especial", "Hambúrguer"), page.select("h3").eachText())
        assertEquals(listOf("Especial"), page.select(".highlight h3").eachText())
    }

    @Test
    fun `without a choice of the store, no product is highlighted`() {
        assertEquals(0, pageWith(burger, burger.copy(product = special.product)).select(".highlight").size)
    }

    @Test
    fun `the chosen product without a photo comes first, in the common size`() {
        val page = pageWith(burger, special.copy(photo = null))

        assertEquals(listOf("Especial", "Hambúrguer"), page.select("h3").eachText())
        assertEquals(0, page.select(".highlight").size)
    }

    @Test
    fun `the chosen product goes back to its place while it is sold out`() {
        val page = pageWith(burger, special.copy(product = special.product.copy(available = false)))

        assertEquals(listOf("Hambúrguer", "Especial"), page.select("h3").eachText())
        assertEquals(0, page.select(".highlight").size)
        assertSoldOut(page, "Especial")
    }

    @Test
    fun `a product without an available size cannot be chosen`() {
        assertSoldOut(pageWith(sized("small" to false, "large" to false)), "Copo")
    }

    @Test
    fun `a product whose required group cannot be filled cannot be chosen`() {
        val page = pageWith(withGroup(min = 2, option("a", 100), option("b", 100, available = false)))

        assertSoldOut(page, "Combo")
        assertEquals("R$ 12,00", page.priceText())
    }

    @Test
    fun `the price starts at the cheapest size that is available`() {
        assertEquals("A partir de R$ 10,00", pageWith(sized("small" to true, "large" to true)).priceText())
        assertEquals("R$ 20,00", pageWith(sized("small" to false, "large" to true)).priceText())
        assertEquals("A partir de R$ 10,00", pageWith(sized("small" to false, "large" to false)).priceText())
    }

    @Test
    fun `the price includes the cheapest required options`() {
        assertEquals("A partir de R$ 28,00", pageWith(withGroup(min = 1, option("a", 1900), option("b", 1800))).priceText())
        assertEquals("R$ 28,00", pageWith(withGroup(min = 1, option("a", 1800), option("b", 1800))).priceText())
        assertEquals("R$ 10,00", pageWith(withGroup(min = 0, option("a", 1900), option("b", 1800))).priceText())
    }

    @Test
    fun `a size can change what is required`() {
        val product = Product(
            "cup", "Copo", available = true, price = null,
            variants = listOf(ProductVariant("only", "Único", Money(1000), available = true, mapOf("options" to GroupOverride(min = 1)))),
            groups = listOf(group(min = 0, option("a", 300))),
        )

        assertEquals("R$ 13,00", pageWith(MenuProduct(product, null)).priceText())
    }

    @Test
    fun `a store without products says that the menu is coming`() {
        val page = pageOf(storeWithPhotos.store.profile, emptyMenu.copy(sections = listOf(MenuSection("new", "Novidades", emptyList()))), sampleNow)

        assertEquals("O cardápio está chegando", page.select("main h2").text())
        assertEquals(0, page.select("nav, article, .notice").size)
    }

    @Test
    fun `a category without products does not appear`() {
        val menu = storeWithPhotos.menu.copy(sections = listOf(MenuSection("new", "Novidades", emptyList()), MenuSection("all", "Lanches", listOf(burger))))
        val page = pageOf(storeWithPhotos.store.profile, menu, sampleNow)

        assertEquals("Lanches", page.select("h2").text())
        assertEquals("Lanches", page.select("nav").text())
    }

    @Test
    fun `the products of the contract can be chosen only when the server accepts them`() {
        val storefront = ClientContract.exampleOf("storefront-open")
        val page = pageOf(storefront["store"].toPublicStore(), storefront.toStoreMenu(), sampleNow)

        assertEquals(listOf("Dupla de frutas", "Suco"), page.select(".sold-out h3").eachText())
        assertEquals("A partir de R$ 15,00", page.select("#product-acai-cup .price").text().plain())
        assertEquals("A partir de R$ 18,00", page.select("#product-build-your-bowl .price").text().plain())
        assertEquals("A partir de R$ 12,00", page.select("#product-smoothie .price").text().plain())
    }

    @Test
    fun `the allergens appear as the store wrote them, and nothing is said without them`() {
        val page = pageWith(burger.copy(allergens = "Contém glúten e leite."), special)

        assertEquals(listOf("Contém glúten e leite."), page.select(".allergens").eachText())
        assertEquals("Hambúrguer", page.select("article:has(.allergens) h3").text())
    }

    private fun assertSoldOut(page: Document, name: String) {
        val card = page.select("article").single { it.select("h3").text() == name }
        assertEquals("Esgotado", card.select(".tag").text())
        assertEquals(0, card.select("a, button").size)
    }

    private fun pageWith(vararg products: MenuProduct): Document =
        pageOf(storeWithPhotos.store.profile, storeWithPhotos.menu.copy(sections = listOf(MenuSection("all", "Tudo", products.toList()))), sampleNow)

    private fun Document.priceText() = select(".price").text().plain()

    private fun String.plain() = replace('\u00a0', ' ')

    private fun sized(vararg sizes: Pair<String, Boolean>): MenuProduct {
        val variants = sizes.mapIndexed { index, (id, available) -> ProductVariant(id, id, Money(1000L * (index + 1)), available) }
        return MenuProduct(Product("cup", "Copo", available = true, variants = variants, groups = emptyList()), null)
    }

    private fun withGroup(min: Int, vararg options: Option) =
        MenuProduct(Product("combo", "Combo", available = true, price = Money(1000), groups = listOf(group(min, *options))), null)

    private fun group(min: Int, vararg options: Option) = OptionGroup("options", "Opções", min, 3, 0, false, options.toList())

    private fun option(id: String, price: Long, available: Boolean = true) = Option(id, id, Money(price), available)
}
