package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

private const val SAMPLE = "Pedidos em preparo, R$ 1.234,56"

@OptIn(ExperimentalTestApi::class)
class DashboardThemeTest {

    @Test
    fun `titles and texts use the fonts of the brand`() = inTheme { typography, widthOf ->
        for (style in listOf(typography.titleLarge, typography.bodyLarge)) {
            assertNotEquals(widthOf(style.copy(fontFamily = FontFamily.Default)), widthOf(style))
        }
        assertNotEquals(widthOf(typography.titleLarge), widthOf(typography.titleLarge.copy(fontFamily = typography.bodyLarge.fontFamily)))
    }

    @Test
    fun `each weight is drawn from the font`() = inTheme { typography, widthOf ->
        for (style in listOf(typography.titleLarge, typography.bodyLarge)) {
            assertNotEquals(widthOf(style.copy(fontWeight = FontWeight.SemiBold)), widthOf(style.copy(fontWeight = FontWeight.Bold)))
        }
    }

    private fun inTheme(check: @Composable (Typography, widthOf: (TextStyle) -> Int) -> Unit) = runComposeUiTest {
        setContent {
            DashboardTheme {
                val measurer = rememberTextMeasurer()
                check(MaterialTheme.typography) { measurer.measure(SAMPLE, it).size.width }
            }
        }
    }
}
