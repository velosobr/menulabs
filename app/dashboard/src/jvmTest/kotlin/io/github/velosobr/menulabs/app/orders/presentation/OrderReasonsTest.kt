package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.velosobr.menulabs.app.PATIENCE
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.paidPix
import io.github.velosobr.menulabs.app.waitForText
import kotlin.time.Clock
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class OrderReasonsTest {

    private val server = FakeOrderServer(Clock.System)

    @Test
    fun `rejecting needs a reason, and nothing comes chosen`() = running(orderOf(1)) {
        onNodeWithText("Recusar").performClick()
        waitForText("Recusar o pedido 1?")
        onAllNodes(isSelected()).assertCountEquals(0)
        onNodeWithText("Recusar pedido").assertIsNotEnabled()

        onNodeWithText("Item indisponível").performClick()
        waitForIdle()
        onNodeWithText("Item indisponível").assertIsSelected()
        onNodeWithText("Recusar pedido").assertIsEnabled().performClick()

        waitForText("Recusado")
        onNodeWithText("WhatsApp").assertExists()
        assertEquals(CancellationReason.ITEM_UNAVAILABLE, server.changeRequests.single().cancellation?.reason)
    }

    @Test
    fun `another reason needs a text, which stays in the store`() = running(orderOf(1)) {
        onNodeWithText("Recusar").performClick()
        waitForText("Outro motivo")
        onNodeWithText("Outro motivo").performClick()

        waitForText("O cliente vê só “Outro motivo”.")
        onNodeWithText("Só a sua loja vê este texto.").assertExists()
        onNodeWithText("Recusar pedido").assertIsNotEnabled()
        onNodeWithText("Conte o motivo").performTextInput(" ")
        waitForIdle()
        onNodeWithText("Recusar pedido").assertIsNotEnabled()
        onNodeWithText("Conte o motivo").performTextInput("Acabou o gás")
        waitForIdle()
        onNodeWithText("Recusar pedido").assertIsEnabled()
    }

    @Test
    fun `cancelling a paid order says what to refund, and leaves the refund to do`() = running(orderOf(1, status = OrderStatus.PREPARING, payment = paidPix)) {
        onNodeWithText("Cancelar").performClick()
        waitForText("Você precisa devolver R$ 44,00")
        onNodeWithText("Faça o Pix de volta pelo seu banco e marque aqui depois.").assertExists()
        onNodeWithText("Pedido do cliente").performClick()
        waitForIdle()
        onNodeWithText("Cancelar pedido").performClick()

        waitForText("Já devolvi R$ 44,00")
        waitUntil(timeoutMillis = PATIENCE) { onAllNodes(hasText("Já devolvi R$ 44,00") and isEnabled() and !hasStateDescription("Carregando")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Já devolvi R$ 44,00").performClick()
        waitForText("Você já devolveu R$ 44,00?")
        assertEquals(1, server.changeRequests.size)
        onNodeWithText("Sim, já devolvi").performClick()
        waitForText("Devolvido")
    }

    @Test
    fun `going back sends nothing`() = running(orderOf(1)) {
        onNodeWithText("Recusar").performClick()
        waitForText("Recusar o pedido 1?")
        onNodeWithText("Voltar").performClick()

        waitUntil(timeoutMillis = PATIENCE) { onAllNodesWithText("Recusar o pedido 1?").fetchSemanticsNodes().isEmpty() }
        assertEquals(0, server.changeRequests.size)
    }

    @Test
    fun `an open question is off without a connection`() = runDesktopComposeUiTest(width = 400, height = 1000) {
        val order = orderOf(1)
        val question = ChangeRequest(order.id, 1, OrderAction.REJECT, Cancellation(CancellationReason.ITEM_UNAVAILABLE, null))
        val state = OrdersState(OrderFeedState.Following(listOf(order), disconnectedSince = openingTime), openingTime, openOrderId = order.id, changes = OrderChangesState(question = question))
        setContent { DashboardTheme { OrdersScreen(state, onAction = {}) } }

        onNodeWithText("Recusar").assertIsNotEnabled()
        onNodeWithText("Recusar pedido").assertIsNotEnabled()
    }

    private fun running(order: Order, check: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 400, height = 1100) {
        server.save(order)
        val viewModel = OrdersViewModel(OrderFeed(server, STORE), SeenOrders(), FakeAlertSound(), changer = OrderChanger(server, STORE))
        setContent { DashboardTheme { OrdersRoot(STORE, SeenOrders(), onStoresClick = {}, viewModel) } }
        waitForText("Cliente Exemplo")
        onNodeWithText("Cliente Exemplo").performClick()
        waitForText("Pedido 1")
        check()
    }
}
