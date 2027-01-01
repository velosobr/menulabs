package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bike
import io.github.velosobr.menulabs.app.resources.store
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private val screenHeight = 800.dp

@OptIn(ExperimentalTestApi::class)
class LayoutTest {

    private var width by mutableStateOf(400.dp)
    private var fontScale by mutableStateOf(1f)
    private var isOpen by mutableStateOf(false)
    private var tab by mutableStateOf(0)

    @Test
    fun `the menu is at the bottom of a phone and at the side of a wide window`() = onScreen {
        assertTrue(topOf("Pedidos") > screenHeight - 100.dp)
        onAllNodesWithText("Brasa 27").assertCountEquals(0)

        width = 700.dp
        assertTrue(topOf("Pedidos") < 200.dp)
        onNodeWithText("Brasa 27").assertExists()
    }

    @Test
    fun `the menu says where the person is and takes them elsewhere`() = onScreen {
        for (size in listOf(400.dp, 1280.dp)) {
            width = size
            tab = 0
            onNodeWithText("Pedidos").assertIsSelected()
            onNodeWithText("Esgotados").assertIsNotSelected().performClick()
            onNodeWithText("Esgotados").assertIsSelected()
        }
    }

    @Test
    fun `the situation of the store appears once in every size`() = onScreen {
        for (size in listOf(400.dp, 800.dp, 1280.dp)) {
            width = size
            onAllNodesWithText("Loja aberta").assertCountEquals(1)
        }
    }

    @Test
    fun `says nothing about a store that it does not know yet`() = runDesktopComposeUiTest(width = 1280, height = 800) {
        val items = mutableStateListOf(MenuItem("Pedidos", Res.drawable.bike))
        setContent {
            DashboardTheme {
                Box(Modifier.requiredSize(width, screenHeight)) {
                    DashboardShell(items, 0, {}, storeName = null, storeStatus = null, onStoreStatusClick = {}) { TopBar("Hoje") }
                }
            }
        }
        for (size in listOf(400.dp, 1280.dp)) {
            width = size
            for (text in listOf("Loja aberta", "Loja pausada", "Loja fechada")) onAllNodesWithText(text).assertCountEquals(0)
        }

        width = 400.dp
        onAllNodesWithText("Pedidos").assertCountEquals(0)
        items += MenuItem("Esgotados", Res.drawable.store)
        onNodeWithText("Pedidos").assertExists()
    }

    @Test
    fun `the open item stays open when the window changes`() = onScreen {
        isOpen = true
        for ((size, isListVisible) in listOf(400.dp to false, 1280.dp to true, 800.dp to false, 1024.dp to true, 400.dp to false)) {
            width = size
            onNodeWithText("Detalhe").assertExists()
            onAllNodesWithText("Lista").assertCountEquals(if (isListVisible) 1 else 0)
        }
        onAllNodesWithText("Pedidos").assertCountEquals(0)
    }

    @Test
    fun `without an open item, a phone shows the list`() = onScreen {
        onNodeWithText("Lista").assertExists()
        onAllNodesWithText("Detalhe").assertCountEquals(0)
    }

    @Test
    fun `a large font leaves room for a single pane, and then for the bottom menu`() = onScreen {
        isOpen = true
        width = 1280.dp
        onNodeWithText("Lista").assertExists()

        fontScale = 1.5f
        onAllNodesWithText("Lista").assertCountEquals(0)
        onNodeWithText("Brasa 27").assertExists()

        fontScale = 2f
        onAllNodesWithText("Brasa 27").assertCountEquals(0)
    }

    @Test
    fun `columns and actions use the width that they have`() = runDesktopComposeUiTest(width = 1280, height = 800) {
        setContent {
            DashboardTheme {
                Box(Modifier.requiredSize(width, screenHeight)) {
                    TwoColumns(first = { Text("Primeira") }, second = { Text("Segunda") })
                    ActionBar { ActionButton("Aceitar", {}, it) }
                }
            }
        }
        assertTrue(topOf("Segunda") > topOf("Primeira"))
        assertEquals(400.dp - 32.dp, onNodeWithText("Aceitar").getUnclippedBoundsInRoot().width)

        width = 1000.dp
        assertEquals(topOf("Primeira"), topOf("Segunda"))
        assertEquals(360.dp, onNodeWithText("Aceitar").getUnclippedBoundsInRoot().width)
    }

    private fun ComposeUiTest.topOf(text: String): Dp = onNodeWithText(text).getUnclippedBoundsInRoot().top

    private fun onScreen(check: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 1280, height = 800) {
        val items = listOf(MenuItem("Pedidos", Res.drawable.bike), MenuItem("Esgotados", Res.drawable.store))
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                DashboardTheme {
                    Box(Modifier.requiredSize(width, screenHeight)) {
                        DashboardShell(items, tab, { tab = it }, "Brasa 27", StoreStatus.OPEN, {}, isInsideDetail = isOpen) {
                            ListDetail(isOpen, topBar = { TopBar("Hoje") }, list = { Text("Lista") }, detail = { Text("Detalhe") })
                        }
                    }
                }
            }
        }
        check()
    }
}
