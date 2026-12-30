package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyNotDefined
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bike
import io.github.velosobr.menulabs.app.resources.store
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ControlsTest {

    @Test
    fun `a field says its name, its value and its error`() = showing("beatriz@", { value, onChange ->
        InputField(value, onChange, "E-mail", error = "Use um e-mail completo.")
    }) {
        onNode(hasSetTextAction() and hasText("E-mail") and hasText("beatriz@"))
            .assert(expectValue(SemanticsProperties.Error, "Use um e-mail completo."))
    }

    @Test
    fun `a field without a problem has no error`() = showing("", { value, onChange -> InputField(value, onChange, "Nome", help = "Como na conta.") }) {
        onNode(hasSetTextAction()).assert(keyNotDefined(SemanticsProperties.Error)).performTextInput("Paulo")

        onNode(hasSetTextAction() and hasText("Paulo")).assertExists()
    }

    @Test
    fun `a field with a limit counts and does not pass it`() = showing("abc", { value, onChange -> InputField(value, onChange, "Motivo", maxLength = 5) }) {
        onNode(hasSetTextAction()).performTextReplacement("abcde")
        onNodeWithText("5/5").assertExists()

        onNode(hasSetTextAction()).performTextReplacement("abcdef")
        onNode(hasSetTextAction() and hasText("abcde")).assertExists()
    }

    @Test
    fun `a password is hidden until the person asks to see it`() = showing("secreta1", { value, onChange -> PasswordField(value, onChange, "Senha") }) {
        onNode(hasSetTextAction()).assert(keyIsDefined(SemanticsProperties.Password)).assert(shows("••••••••"))

        onNodeWithContentDescription("Mostrar a senha").performClick()
        onNode(hasSetTextAction()).assert(shows("secreta1"))

        onNodeWithContentDescription("Esconder a senha").performClick()
        onNode(hasSetTextAction()).assert(shows("••••••••"))
    }

    @Test
    fun `a search says what it looks for, even with a text`() = showing("bacon", { value, onChange -> SearchField(value, onChange, "Buscar produto") }) {
        onNodeWithContentDescription("Buscar produto").assert(hasText("bacon"))
    }

    @Test
    fun `one choice of many replaces the other`() = showing(0, { value, onChange ->
        listOf("Item indisponível", "Outro motivo").forEachIndexed { index, text -> RadioOption(text, index == value, { onChange(index) }) }
    }) {
        onNodeWithText("Outro motivo").assertIsNotSelected().assert(hasRole(Role.RadioButton)).performClick()

        onNodeWithText("Outro motivo").assertIsSelected()
        onNodeWithText("Item indisponível").assertIsNotSelected()
    }

    @Test
    fun `filters and segments say which one is on`() = showing(0, { value, onChange ->
        FilterRow(listOf("Todos", "Novos"), value, onChange)
        SegmentedRow(listOf(Segment("Entrega", Res.drawable.bike), Segment("Retirada", Res.drawable.store)), value, onChange)
    }) {
        for ((off, on) in listOf("Novos" to "Todos", "Retirada" to "Entrega")) {
            onNodeWithText(on).assertIsSelected()
            onNodeWithText(off).assertIsNotSelected()
        }
        onNodeWithText("Novos").performClick()
        onNodeWithText("Retirada").assertIsSelected()
        onNodeWithText("Entrega").performClick()
        onNodeWithText("Todos").assertIsSelected()
    }

    @Test
    fun `an extra and a switch can be turned on and off by their names`() = showing(false, { value, onChange ->
        CheckOption("Queijo cheddar", value, onChange)
        SwitchRow("Ovo", "Disponível", value, onChange)
    }) {
        onNodeWithText("Queijo cheddar").assert(hasRole(Role.Checkbox)).assertIsOff().performClick()
        onNodeWithText("Ovo").assert(hasRole(Role.Switch)).assertIsOn().performClick()
        onNodeWithText("Queijo cheddar").assertIsOff()
    }

    @Test
    fun `the quantity changes one by one and stops at the limits`() = showing(1, { value, onChange ->
        QuantityStepper(value, onChange, "Duplo bacon", range = 0..2)
    }) {
        onNodeWithContentDescription("Aumentar Duplo bacon").performClick()
        onNodeWithText("2").assertExists()
        onNodeWithContentDescription("Aumentar Duplo bacon").assertIsNotEnabled()

        repeat(2) { onNodeWithContentDescription("Diminuir Duplo bacon").assertIsEnabled().performClick() }
        onNodeWithText("0").assertExists()
        onNodeWithContentDescription("Diminuir Duplo bacon").assertIsNotEnabled()
    }

    private fun shows(text: String) = expectValue(SemanticsProperties.EditableText, AnnotatedString(text))

    private fun hasRole(role: Role) = expectValue(SemanticsProperties.Role, role)

    private fun <T> showing(
        initialValue: T,
        content: @Composable (value: T, onChange: (T) -> Unit) -> Unit,
        check: suspend ComposeUiTest.() -> Unit,
    ) = runComposeUiTest {
        var value by mutableStateOf(initialValue)
        setContent { DashboardTheme { Column { content(value) { value = it } } } }
        check()
    }
}
