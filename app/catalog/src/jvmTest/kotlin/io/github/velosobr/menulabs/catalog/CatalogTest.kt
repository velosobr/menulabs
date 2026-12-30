package io.github.velosobr.menulabs.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

@OptIn(ExperimentalTestApi::class)
class CatalogTest {

    @TestFactory
    fun `opens each section on a phone and on a computer`(): List<DynamicTest> = listOf(400, 1280).flatMap { width ->
        catalogSections.map { section ->
            dynamicTest("${section.title}, $width dp") {
                runDesktopComposeUiTest(width = width, height = 800) {
                    setContent { Catalog(section.title) }

                    onNodeWithText(if (section.page == null) section.title else "148").assertExists()
                }
            }
        }
    }

    @Test
    fun `changes the theme and the size of the font`() = runDesktopComposeUiTest(width = 400, height = 800) {
        setContent { Catalog(section = "Etiquetas") }
        val height = onNodeWithText("Recebido").fetchSemanticsNode().size.height

        onNodeWithText("Fonte ampliada").performClick()
        assertTrue(onNodeWithText("Recebido").fetchSemanticsNode().size.height > height)

        val themes = listOf("Tema claro", "Tema escuro")
        val offered = themes.single { onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText(offered).performClick()
        onNodeWithText((themes - offered).single()).assertExists()
    }

    @Test
    fun `opens a single section, with its dialog`() = runDesktopComposeUiTest(width = 400, height = 800) {
        setContent { Catalog(section = "Diálogo") }

        onNode(isDialog()).assertExists()
        onNodeWithText("Botões").assertDoesNotExist()
    }
}
