package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyNotDefined
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ActionButtonTest {

    private var clicks = 0

    @Test
    fun `answers to a click`() = runComposeUiTest {
        show()

        onNodeWithText("Aceitar pedido").assert(keyNotDefined(SemanticsProperties.StateDescription)).performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun `while loading, keeps its name, says it, and ignores another click`() = runComposeUiTest {
        mainClock.autoAdvance = false
        show(isLoading = true)

        onNodeWithText("Aceitar pedido").assert(expectValue(SemanticsProperties.StateDescription, "Carregando")).performClick()

        assertEquals(0, clicks)
    }

    @Test
    fun `when disabled, says it and ignores the click`() = runComposeUiTest {
        show(isEnabled = false)

        onNodeWithText("Aceitar pedido").assertIsNotEnabled().performClick()

        assertEquals(0, clicks)
    }

    private fun ComposeUiTest.show(isEnabled: Boolean = true, isLoading: Boolean = false) = setContent {
        DashboardTheme { ActionButton("Aceitar pedido", { clicks++ }, isEnabled = isEnabled, isLoading = isLoading) }
    }
}
