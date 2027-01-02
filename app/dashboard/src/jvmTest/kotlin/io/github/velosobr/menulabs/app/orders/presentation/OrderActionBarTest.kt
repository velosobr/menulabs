package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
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
import io.github.velosobr.menulabs.app.orders.paidPix
import io.github.velosobr.menulabs.app.orders.pendingPix
import io.github.velosobr.menulabs.app.orders.request
import io.github.velosobr.menulabs.app.waitForText
import kotlin.time.Clock
import kotlinx.coroutines.awaitCancellation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class OrderActionBarTest {

    private val server = FakeOrderServer(Clock.System)
    private val loading = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Carregando")

    @Test
    fun `each state has its next step`() {
        val cash = orderOf(1)
        val cases = listOf(
            orderOf(1, payment = pendingPix) to "Aceitar pedido",
            orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix) to "Confirmar Pix recebido",
            orderOf(1, status = OrderStatus.ACCEPTED, payment = paidPix) to "Começar preparo",
            orderOf(1, status = OrderStatus.PREPARING) to "Marcar como pronto",
            cash.copy(status = OrderStatus.READY, nextStatuses = listOf(OrderStatus.OUT_FOR_DELIVERY)) to "Saiu para entrega",
            orderOf(1, status = OrderStatus.READY) to "Recebi R$ 44,00 e entreguei",
            orderOf(1, status = OrderStatus.READY, payment = paidPix) to "Marcar como entregue",
            orderOf(1, status = OrderStatus.CANCELLED, payment = dueRefund) to "Já devolvi R$ 44,00",
        )
        val buttons = cases.map { it.second }
        for ((order, button) in cases) {
            val state = OrdersState(OrderFeedState.Following(listOf(order), null), openingTime, openOrderId = order.id, changes = OrderChangesState())
            showing(state) {
                onNode(hasText(button) and hasClickAction()).assertIsEnabled().assertIsDisplayed()
                for (other in buttons - button) onNode(hasText(other) and hasClickAction()).assertDoesNotExist()
            }
        }
    }

    @Test
    fun `there is no bar without a next step, or while the server does not answer to the changes`() {
        val unknown = orderOf(1, status = OrderStatus.UNKNOWN)
        showing(OrdersState(OrderFeedState.Following(listOf(unknown), null), openingTime, openOrderId = unknown.id, changes = OrderChangesState())) {
            assertNoAction()
            onNodeWithText("Atualize o app para mudar este pedido").assertExists()
        }
        showing(OrdersState(OrderFeedState.Following(listOf(orderOf(1)), null), openingTime, openOrderId = "order-1")) { assertNoAction() }
    }

    @Test
    fun `only the touched button waits, and the other one is off`() {
        val order = orderOf(1)
        for ((action, touched, other) in listOf(Triple(OrderAction.ACCEPT, "Aceitar pedido", "Recusar"), Triple(OrderAction.REJECT, "Recusar", "Aceitar pedido"))) {
            showing(OrdersState(OrderFeedState.Following(listOf(order), null), openingTime, openOrderId = order.id, changes = OrderChangesState(sending = mapOf(order.id to action)))) {
                onNodeWithText(touched).assertIsEnabled().assert(loading)
                onNodeWithText(other).assertIsNotEnabled().assert(!loading)
            }
        }
    }

    @Test
    fun `accepts with a tap, on a phone`() = running(orderOf(1)) {
        openOrder()
        onNodeWithText("Aceitar pedido").performClick()

        waitForText("Aceito")
        waitUntil(timeoutMillis = PATIENCE) { isReady("Começar preparo") }
        onNodeWithText("Começar preparo").performClick()
        waitForText("Em preparo")
        assertEquals(listOf(OrderAction.ACCEPT, OrderAction.PREPARE), server.changeRequests.map { it.action })
    }

    @Test
    fun `accepts the order beside the list, and it stops ringing`() = running(orderOf(1), width = 1100) {
        waitForText("Pedido novo: 1")
        server.onChange = { awaitCancellation() }

        onNodeWithText("Aceitar pedido").performClick()

        waitUntil(timeoutMillis = PATIENCE) { onAllNodesWithText("Pedido novo: 1").fetchSemanticsNodes().isEmpty() }
        onNodeWithText("Aceitar pedido").assert(loading)
    }

    @Test
    fun `the Pix asks to check the bank before anything is sent`() = running(orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)) {
        openOrder()
        onNodeWithText("Confirmar Pix recebido").performClick()
        waitForText("O Pix de R$ 44,00 caiu na sua conta?")
        onNodeWithText("Confira no extrato do banco. Comprovante enviado pelo cliente pode ser falso.").assertExists()
        onNodeWithText("Ainda não").performClick()
        waitUntil(timeoutMillis = PATIENCE) { onAllNodesWithText("Sim, recebi").fetchSemanticsNodes().isEmpty() }
        assertEquals(0, server.changeRequests.size)

        onNodeWithText("Confirmar Pix recebido").performClick()
        waitForText("Sim, recebi")
        onNodeWithText("Sim, recebi").performClick()

        waitForText("Confirmado")
    }

    @Test
    fun `everything is off without a connection, also an open question`() {
        val order = orderOf(1, status = OrderStatus.ACCEPTED, payment = pendingPix)
        val changes = OrderChangesState(question = order.request(OrderAction.CONFIRM_PIX))
        showing(OrdersState(OrderFeedState.Following(listOf(order), disconnectedSince = openingTime), openingTime, openOrderId = order.id, changes = changes)) {
            onNodeWithText("Confirmar Pix recebido").assertIsNotEnabled()
            onNodeWithText("Sim, recebi").assertIsNotEnabled()
            onNodeWithText("Ainda não").assertIsEnabled()
            onNodeWithText("WhatsApp").assertIsEnabled()
        }
    }

    @Test
    fun `says what failed, and tries again`() = running(orderOf(1)) {
        openOrder()
        server.onChange = { ApiResult.Failure(ApiError.NETWORK) }
        onNodeWithText("Aceitar pedido").performClick()
        waitForText("O pedido 1 não foi aceito")

        server.onChange = { ApiResult.Success(server.apply(it)) }
        onNodeWithText("Tentar de novo").performClick()

        waitForText("Aceito")
    }

    @Test
    fun `says who changed the order first`() = running(orderOf(1, status = OrderStatus.ACCEPTED)) {
        openOrder()
        server.onChange = {
            ApiResult.Failure(ApiError.ORDER_CONFLICT).also { server.save(server.latest("order-1").movedTo(OrderStatus.READY, "João")) }
        }
        onNodeWithText("Começar preparo").performClick()

        waitForText("João já marcou como pronto")
        onNodeWithText("Atualizamos o pedido com a mudança feita em outro aparelho.").assertExists()
        onNodeWithText("Recebi R$ 44,00 e entreguei").assertExists()
    }

    @Test
    fun `the last order can end, and stays on the screen until the person goes back`() = running(orderOf(1, status = OrderStatus.READY)) {
        openOrder()
        onNodeWithText("Recebi R$ 44,00 e entreguei").performClick()

        waitForText("Concluído")
        waitUntil(timeoutMillis = PATIENCE) { onAllNodes(hasText("Recebi", substring = true) and hasClickAction()).fetchSemanticsNodes().isEmpty() }
        onNodeWithContentDescription("Voltar").performClick()
        waitForText("Tudo em dia")
    }

    private fun ComposeUiTest.assertNoAction() {
        onNodeWithText("Pedido 1").assertExists()
        for (button in listOf("Aceitar", "Marcar", "Começar", "Recusar", "Cancelar")) onNodeWithText(button, substring = true).assertDoesNotExist()
    }

    private fun ComposeUiTest.isReady(button: String) = onAllNodes(hasText(button) and isEnabled() and !loading).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.openOrder() {
        waitForText("Cliente Exemplo")
        onNodeWithText("Cliente Exemplo").performClick()
        waitForText("Pedido 1")
    }

    private fun showing(state: OrdersState, check: ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 400, height = 1000) {
        setContent { DashboardTheme { OrdersScreen(state, onAction = {}) } }
        check()
    }

    private fun running(order: Order, width: Int = 400, check: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width, height = 1000) {
        server.save(order)
        val viewModel = OrdersViewModel(OrderFeed(server, STORE), SeenOrders(), FakeAlertSound(), changer = OrderChanger(server, STORE))
        setContent { DashboardTheme { OrdersRoot(STORE, SeenOrders(), onStoresClick = {}, viewModel) } }
        check()
    }
}
