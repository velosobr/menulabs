package io.github.velosobr.menulabs.shared

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class StoreBrandTest {

    private val pageSurfaces = listOf("#FFFFFF", "#F6F8F5", "#ECF1EB").map(::colorOf)

    @ParameterizedTest
    @CsvSource(
        "Brasa 27,       #C62E1F, #FFFFFF, #FAEEED, #C62E1F, ",
        "Marmita da Lu,  #1F7A3D, #FFFFFF, #EDF4EF, #1F7A3D, ",
        "Roxo Gelado,    #6B2C91, #FFFFFF, #F3EEF6, #6B2C91, ",
        "Forno da Vila,  #F2B01E, #000000, #FEF9ED, #8C6611, #B18016",
    )
    fun `gives the colors of the approved design`(
        store: String,
        brand: String,
        buttonText: String,
        selected: String,
        text: String,
        border: String?,
    ) {
        val color = colorOf(brand)

        assertEquals(buttonText, color.button().text.hex, store)
        assertEquals(selected, color.selectedBackground().hex, store)
        assertEquals(text, color.textOn(pageSurfaces).hex, store)
        assertEquals(border, color.buttonBorderOn(pageSurfaces)?.hex, store)
    }

    private fun colorOf(hex: String): RgbColor = checkNotNull(RgbColor.parse(hex))
}
