package io.github.velosobr.menulabs.shared

import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ProductTest {

    @Test
    fun `prices stay between zero and the maximum`() {
        listOf(Money.ZERO, Money.MAX_PRICE).forEach { price -> assertDoesNotThrow { option(price = price) } }
        listOf(Money(-1), Money.MAX_PRICE + Money(1)).forEach { price ->
            assertThrows(IllegalArgumentException::class.java) { option(price = price) }
        }
    }

    @Test
    fun `a product has either a price or variants`() {
        val variant = ProductVariant(id = "small", name = "300 ml", price = Money(1500), available = true)

        assertThrows(IllegalArgumentException::class.java) { product(price = null) }
        assertThrows(IllegalArgumentException::class.java) { product(price = Money(100), variants = listOf(variant)) }
    }

    @Test
    fun `group limits are consistent`() {
        assertThrows(IllegalArgumentException::class.java) { group(max = 0) }
        assertThrows(IllegalArgumentException::class.java) { group(max = 31) }
        assertThrows(IllegalArgumentException::class.java) { group(min = 3, max = 2) }
        assertThrows(IllegalArgumentException::class.java) { group(max = 2, includedQuantity = 3) }
    }

    @Test
    fun `every problem of a selection is returned together`() {
        val product = product(price = Money(1000), groups = listOf(group(min = 1, options = listOf(option(), option("kiwi", available = false)))))
        val selection = ProductSelection(options = listOf(SelectedOption("toppings", "kiwi", 1), SelectedOption("sauces", "honey", 1)))

        val result = priceProduct(product, selection) as Validated.Invalid

        assertEquals(listOf("options.toppings.kiwi", "options.sauces.honey"), result.errors.map { it.path })
    }

    @Test
    fun `quantities cannot overflow the group limit`() {
        val product = product(price = Money(1000), groups = listOf(group(max = 2, allowRepeat = true)))
        val twice = List(2) { SelectedOption("toppings", "banana", Int.MAX_VALUE) }

        val result = priceProduct(product, ProductSelection(options = twice)) as Validated.Invalid

        assertEquals(DomainErrorCode.GROUP_ABOVE_MAX, result.errors.single().code)
    }

    private fun product(price: Money?, variants: List<ProductVariant> = emptyList(), groups: List<OptionGroup> = emptyList()) =
        Product(id = "acai", name = "Açaí", available = true, price = price, variants = variants, groups = groups)

    private fun group(
        min: Int = 0,
        max: Int = 6,
        includedQuantity: Int = 0,
        allowRepeat: Boolean = false,
        options: List<Option> = listOf(option()),
    ) = OptionGroup("toppings", "Acompanhamentos", min, max, includedQuantity, allowRepeat, options)

    private fun option(id: String = "banana", price: Money = Money(200), available: Boolean = true) =
        Option(id, "Banana", price, available)
}
