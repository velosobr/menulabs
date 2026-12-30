package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private const val PHONE = 400
private const val COMPUTER = 1280

@OptIn(ExperimentalTestApi::class)
class FeedbackTest {

    private val events = mutableListOf<String>()

    @Test
    fun `a dialog tells apart who confirms and who gives up`() {
        for (answer in listOf("Sim, recebi", "Ainda não")) {
            showing({ ConfirmDialog("O Pix caiu?", "Confira.", "Sim, recebi", "Ainda não", { events += "Sim, recebi" }, { events += "Ainda não" }) }) {
                onNode(isDialog()).assertExists()
                onNodeWithText(answer).performClick()
            }
        }
        assertEquals(listOf("Sim, recebi", "Ainda não"), events)
    }

    @Test
    fun `a sheet comes from the bottom of a phone, and its handle closes it`() = showing({ sheet() }, PHONE) {
        onNodeWithText("Conteúdo").assertExists()
        onNodeWithContentDescription("Fechar").performClick()
        waitForIdle()

        assertEquals(listOf("closed"), events)
    }

    @Test
    fun `a sheet opens in the middle of a wide window`() = showing({ sheet() }, COMPUTER) {
        onNodeWithText("Conteúdo").assertExists()
        onNodeWithContentDescription("Fechar").assertDoesNotExist()
    }

    @Test
    fun `a notice is read as soon as it appears, and its action is apart`() = showing({
        Notice("A loja está pausada", "Retome quando puder.", NoticeStyle.WARNING, actionText = "Retomar", onActionClick = { events += "resumed" })
    }) {
        onNodeWithText("A loja está pausada").assert(expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)).assertHasNoClickAction()
        onNodeWithText("Retomar").performClick()

        assertEquals(listOf("resumed"), events)
    }

    @Test
    fun `a quick notice tells that its action was asked`() {
        val host = SnackbarHostState()
        showing({
            QuickNoticeHost(host)
            LaunchedEffect(host) { events += host.showSnackbar("Ovo esgotado", "Desfazer", duration = SnackbarDuration.Indefinite).name }
        }) {
            onNodeWithText("Desfazer").performClick()
            waitForIdle()
        }
        assertEquals(listOf(SnackbarResult.ActionPerformed.name), events)
    }

    @Test
    fun `a line is a single item, and only answers when it opens something`() = showing({
        ListRow("148", "Marina Souza", "Retirada", isSelected = true, onClick = { events += "opened" }) { Text("Recebido") }
        ListRow("147", "Rafael Torres", null) { Text("Aceito") }
    }) {
        onNodeWithText("147").assertHasNoClickAction()
        onNodeWithText("Recebido").assertHasClickAction().assertIsSelected().assertWidthIsAtLeast(300.dp).performClick()

        assertEquals(listOf("opened"), events)
    }

    @Test
    fun `the screen reader hears that the list is loading`() = showing({ LoadingCards() }) {
        onNodeWithContentDescription("Carregando").assertExists()
    }

    @Composable
    private fun sheet() = ChoiceSheet("Cancelar o pedido 148?", "Não dá para desfazer.", { events += "closed" }) { Text("Conteúdo") }

    private fun showing(content: @Composable () -> Unit, width: Int = PHONE, check: suspend ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = width, height = 800) {
            setContent { DashboardTheme { Column { content() } } }
            check()
        }
}
