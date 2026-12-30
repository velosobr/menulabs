package io.github.velosobr.menulabs.bff.storefront.page

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.io.ClassPathResource
import tools.jackson.databind.json.JsonMapper
import kotlin.math.pow

private val pageSurfaces = listOf("#FFFFFF", "#F6F8F5", "#ECF1EB")

class BrandStylesTest {

    private val brandStyles = BrandStyles(ClassPathResource("storefront/menulabs.tokens.json"), JsonMapper())

    @Test
    fun `a light color keeps the button and changes the text and the border`() {
        assertEquals(
            ":root{--store-color:#F2B01E;--store-on-color:#000000;--store-pressed:#F4B939;--store-border:#B18016;" +
                "--store-soft:#FEF9ED;--store-text:#8C6611;}",
            brandStyles.cssOf("#F2B01E"),
        )
    }

    @Test
    fun `every color is readable on every surface, including its own soft background`() {
        val levels = (0..255 step 15).toList()
        val colors = levels.flatMap { red -> levels.flatMap { green -> levels.map { blue -> "#%02X%02X%02X".format(red, green, blue) } } }

        val problems = colors.flatMap { color ->
            val styles = Regex("--store-([a-z-]+):(#[0-9A-F]{6});").findAll(brandStyles.cssOf(color)).associate { it.groupValues[1] to it.groupValues[2] }
            val soft = styles.getValue("soft")
            listOf(
                "text" to (pageSurfaces + soft).minOf { contrast(styles.getValue("text"), it) } / 4.5,
                "border" to pageSurfaces.minOf { contrast(styles.getValue("border"), it) } / 3,
                "button" to contrast(styles.getValue("on-color"), styles.getValue("color")) / 4.5,
                "pressed" to contrast(styles.getValue("on-color"), styles.getValue("pressed")) / 4.5,
            ).filter { (_, ratio) -> ratio < 1 }.map { (use, _) -> "$use of $color" }
        }

        assertTrue(colors.size > 5_000)
        assertEquals(emptyList<String>(), problems)
    }

    private fun contrast(first: String, second: String): Double {
        val (dark, light) = listOf(first, second).map(::luminance).sorted()
        return (light + 0.05) / (dark + 0.05)
    }

    private fun luminance(hex: String): Double {
        val (red, green, blue) = hex.drop(1).chunked(2).map { it.toInt(16) / 255.0 }
            .map { if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }
}
