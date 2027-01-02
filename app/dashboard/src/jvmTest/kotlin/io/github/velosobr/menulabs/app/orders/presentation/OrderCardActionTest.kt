package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.velosobr.menulabs.app.PATIENCE
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.dueRefund
import io.github.velosobr.menulabs.app.orders.movedTo
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.pendingPix
import io.github.velosobr.menulabs.app.waitForText
import kotlin.time.Clock
import kotlin.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class OrderCardActionTest {

    private val server = FakeOrderServer(Clock.System)
    private val sound = FakeAlertSound()

    @Test
    fun `accepts from the queue without opening the order, and the sound stops`() = running(orderOf(1)) {
        waitUntil(timeoutMillis = PATIENCE) { sound.isPlaying }

        onNodeWithText("Aceitar pedido").performClick()

        waitForText("Aceito")
        waitUntil(timeoutMillis = PATIENCE) { !sound.isPlaying }
        onNodeWithText("Pedidos").assertExists()
        onNodeWithText("Pedido novo", substring = true).assertDoesNotExist()
        waitForText("Começar preparo")
    }

    @Test
    fun `an accept that failed keeps ringing`() = running(orderOf(1)) {
        server.onChange = { ApiResult.Failure(ApiError.NETWORK) }
        waitForText("Aceitar pedido")
        onNodeWithText("Aceitar pedido").performClick()

        waitForText("O pedido 1 não foi aceito")
        val before = sound.plays
        waitUntil(timeoutMillis = PATIENCE) { sound.plays > before }
    }

    @Test
    fun `a touch outside of the button opens the order`() = running(orderOf(1)) {
        waitForText("Cliente Exemplo")
        onNodeWithText("Cliente Exemplo").performClick()

        waitForText("Pedido 1")
        assertEquals(0, server.changeRequests.size)
    }

    @Test
    fun `the Pix asks the same question of the detail`() = running(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)) {
        waitForText("Confirmar Pix recebido")
        onNodeWithText("Confirmar Pix recebido").performClick()

        waitForText("O Pix de R$ 44,00 caiu na sua conta?")
        assertEquals(0, server.changeRequests.size)
        onNodeWithText("Sim, recebi").performClick()
        waitForText("Começar preparo")
    }

    @Test
    fun `says who changed the order first`() = running(orderOf(1), orderOf(2, status = OrderStatus.PREPARING)) {
        server.onChange = {
            ApiResult.Failure(ApiError.ORDER_CONFLICT).also { server.save(server.latest("order-1").movedTo(OrderStatus.REJECTED, "João")) }
        }
        waitForText("Aceitar pedido")
        onNodeWithText("Aceitar pedido").performClick()

        waitForText("Pedido 1: João já recusou o pedido")
        onNodeWithText("Tentar de novo").assertDoesNotExist()
    }

    @Test
    fun `shows the next step of each order, and nothing where there is none`() {
        val refund = orderOf(3, status = OrderStatus.CANCELLED, payment = dueRefund)
        showing(listOf(orderOf(4, status = OrderStatus.UNKNOWN), refund, orderOf(2, status = OrderStatus.PREPARING))) {
            onNodeWithText("Marcar como devolvido").assertIsEnabled()
            onNodeWithText("Marcar como pronto").assertIsEnabled()
            onAllNodes(hasText("Marcar", substring = true)).assertCountEquals(2)
        }
        showing(listOf(orderOf(1)), changes = null) { onNodeWithText("Aceitar pedido").assertDoesNotExist() }
    }

    @Test
    fun `waits for the answer of one order, and leaves the others working`() {
        showing(listOf(orderOf(2), orderOf(1)), OrderChangesState(sending = mapOf("order-2" to OrderAction.ACCEPT))) {
            val loading = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Carregando")
            onAllNodesWithText("Aceitar pedido").assertCountEquals(2)
            onAllNodes(hasText("Aceitar pedido") and loading).assertCountEquals(1)
        }
    }

    @Test
    fun `is off without a connection`() = showing(listOf(orderOf(1)), disconnectedSince = openingTime) {
        onNodeWithText("Aceitar pedido").assertIsNotEnabled()
    }

    private fun showing(
        orders: List<Order>,
        changes: OrderChangesState? = OrderChangesState(),
        disconnectedSince: Instant? = null,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 400, height = 1400) {
        val state = OrdersState(OrderFeedState.Following(orders, disconnectedSince), openingTime, changes = changes)
        setContent { DashboardTheme { OrdersScreen(state, onAction = {}) } }
        check()
    }

    private fun running(vararg orders: Order, check: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 400, height = 1000) {
        server.save(*orders)
        val viewModel = OrdersViewModel(OrderFeed(server, STORE), SeenOrders(), sound, changer = OrderChanger(server, STORE))
        setContent { DashboardTheme { OrdersRoot(STORE, SeenOrders(), onStoresClick = {}, viewModel) } }
        check()
    }
}
