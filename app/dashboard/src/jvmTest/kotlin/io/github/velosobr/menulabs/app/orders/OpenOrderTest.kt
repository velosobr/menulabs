package io.github.velosobr.menulabs.app.orders

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.presentation.OrdersRoot
import io.github.velosobr.menulabs.app.orders.presentation.OrdersViewModel
import io.github.velosobr.menulabs.app.waitForText
import java.io.Serializable
import kotlin.time.Clock
import org.junit.jupiter.api.Test

private val phone = 400.dp
private val computer = 1000.dp

@OptIn(ExperimentalTestApi::class)
class OpenOrderTest {

    private val server = FakeOrderServer(Clock.System)
    private val sound = FakeAlertSound()
    private var width by mutableStateOf(phone)
    private val systemBack = DirectNavigationEventInput()

    @Test
    fun `a phone opens the order alone, and the queue comes back where it was`() = onScreen(phone, *Array(30) { named(it + 1) }) {
        waitForText("Cliente 30")
        onNodeWithText("Novos 30").performClick()
        onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        onNodeWithText("Cliente 10").performClick()

        waitForText("Pedido 10")
        onNodeWithText("Cliente 10").assertExists()
        onNodeWithText("2 X-salada").assertExists()
        onNodeWithText("Dinheiro").assertExists()
        onAllNodesWithText("Cliente 11").assertCountEquals(0)

        onNodeWithContentDescription("Voltar").performClick()
        waitForText("Cliente 10")
        onNodeWithText("Cliente 10").assertIsDisplayed()
        onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        onNodeWithText("Novos 30").assertIsSelected()
    }

    @Test
    fun `the way back of the system also closes the order`() = onScreen(phone, named(1)) {
        waitForText("Cliente 1")
        onNodeWithText("Cliente 1").performClick()
        waitForText("Pedido 1")

        runOnIdle { systemBack.backCompleted() }

        waitForText("Pedidos")
    }

    @Test
    fun `a wide screen shows the first order, and a new one does not take its place`() = onScreen(computer, named(1), named(2)) {
        waitForText("Cliente 1")
        assertBeside("Cliente 2")

        server.save(named(3))
        waitForText("Cliente 3")
        assertBeside("Cliente 2")

        onNodeWithText("Cliente 1").performClick()
        assertBeside("Cliente 1")
        onNodeWithText("Cliente 1", isRow = true).assertIsSelected()
    }

    @Test
    fun `what is open follows the changes, and leaves with the order`() = onScreen(phone, named(1), named(2)) {
        waitForText("Cliente 1")
        onNodeWithText("Cliente 1").performClick()
        waitForText("Pedido 1")

        server.save(named(1, version = 2, OrderStatus.PREPARING))
        waitForText("Em preparo")

        server.save(named(1, version = 3, OrderStatus.COMPLETED, isOpen = false))
        waitForText("Cliente 2")
        onNodeWithText("Pedido 1").assertDoesNotExist()
    }

    @Test
    fun `a wide screen shows another order when the open one leaves`() = onScreen(computer, named(1), named(2)) {
        waitForText("Cliente 1")
        onNodeWithText("Cliente 1").performClick()
        assertBeside("Cliente 1")

        server.save(named(1, version = 2, OrderStatus.COMPLETED, isOpen = false))

        waitUntil { onAllNodesWithText("Cliente 1").fetchSemanticsNodes().isEmpty() }
        assertBeside("Cliente 2")
    }

    @Test
    fun `the same order stays open when the window changes`() = onScreen(computer, named(1), named(2)) {
        waitForText("Cliente 1")
        width = phone
        waitForText("Cliente 1")
        onNodeWithText("Pedido 2").assertDoesNotExist()

        onNodeWithText("Cliente 1").performClick()
        waitForText("Pedido 1")
        width = computer
        waitForText("Pedidos")
        assertBeside("Cliente 1")
        width = phone
        waitForText("Pedido 1")
    }

    @Test
    fun `says that the connection is lost also over an open order`() = onScreen(phone, named(1)) {
        waitForText("Cliente 1")
        onNodeWithText("Cliente 1").performClick()
        waitForText("Pedido 1")

        server.refuse(ApiError.NETWORK)
        waitForText("Sem conexão desde", isWhole = false)
        onNodeWithText("Pedido 1").assertExists()
    }

    @Test
    fun `the notice says which order is new, opens it, and stops the sound`() = onScreen(phone, named(1)) {
        waitForText("Pedido novo: 1")
        waitUntil { sound.isPlaying }

        onNodeWithText("Toque para ver e parar o som").performClick()

        waitForText("Pedido 1")
        waitUntil { !sound.isPlaying }
        onNodeWithText("Pedido novo", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("Voltar").performClick()
        waitForText("Cliente 1")
        onNodeWithText("Pedido novo", substring = true).assertDoesNotExist()
    }

    @Test
    fun `with several new orders, the notice opens the one that waits the longest, also over an open order`() = onScreen(phone, named(1), named(2), named(3)) {
        waitForText("3 pedidos novos")
        onNodeWithText("Toque para ver o 1").performClick()

        waitForText("Pedido 1")
        waitForText("2 pedidos novos")
        onNodeWithText("Toque para ver o 2").performClick()

        waitForText("Pedido 2")
        onNodeWithText("Pedido novo: 3").assertIsDisplayed()
        val before = sound.plays
        waitUntil(timeoutMillis = 6_000) { sound.plays > before }
    }

    @Test
    fun `a filter does not hide the notice of a new order`() = onScreen(phone, named(1, status = OrderStatus.READY)) {
        waitForText("Prontos 1")
        onNodeWithText("Prontos 1").performScrollTo().performClick()

        server.save(named(2))

        waitForText("Pedido novo: 2")
        onNodeWithText("Cliente 2").assertDoesNotExist()
        onNodeWithText("Pedido novo: 2").performClick()
        waitForText("Pedido 2")
    }

    @Test
    fun `an order beside the list still waits for someone to choose it`() = onScreen(computer, named(1)) {
        waitForText("Pedido novo: 1")
        assertBeside("Cliente 1")
        waitUntil { sound.plays > 0 }

        onNodeWithText("Cliente 1", isRow = true).performClick()

        waitUntil { onAllNodesWithText("Pedido novo: 1").fetchSemanticsNodes().isEmpty() && !sound.isPlaying }
    }

    @Test
    fun `the screen reader announces the notice`() = onScreen(phone, named(1)) {
        waitForText("Pedido novo: 1")
        onNodeWithText("Pedido novo: 1")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive))
            .assertHasClickAction()
    }

    private fun named(number: Int, version: Long = 1, status: OrderStatus = OrderStatus.RECEIVED, isOpen: Boolean = true): Order =
        orderOf(number, version, status, isOpen).copy(customer = Customer("Cliente $number", phone = null))

    private fun ComposeUiTest.assertBeside(customer: String) {
        waitUntil("$customer is beside the list") { onAllNodesWithText(customer).fetchSemanticsNodes().size == 2 }
    }

    private fun ComposeUiTest.onNodeWithText(text: String, isRow: Boolean) =
        onAllNodesWithText(text)[if (isRow) 0 else 1]

    /** Android only saves what fits in a Bundle, and stops the app otherwise. */
    private fun canAndroidSave(value: Any): Boolean = value is Serializable && value !is Function<*>

    private fun onScreen(size: Dp, vararg waiting: Order, check: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 1000, height = 900) {
        width = size
        server.save(*waiting)
        val viewModel = OrdersViewModel(OrderFeed(server, STORE), SeenOrders(), sound)
        setContent {
            val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
            LaunchedEffect(dispatcher) { dispatcher.addInput(systemBack) }
            CompositionLocalProvider(LocalSaveableStateRegistry provides remember { SaveableStateRegistry(null, ::canAndroidSave) }) {
                Box(Modifier.requiredSize(width, 900.dp)) { OrdersRoot(STORE, SeenOrders(), onStoresClick = {}, viewModel) }
            }
        }
        check()
    }
}
