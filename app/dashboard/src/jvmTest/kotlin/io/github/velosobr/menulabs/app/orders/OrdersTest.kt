package io.github.velosobr.menulabs.app.orders

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderFilter
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.presentation.OrdersAction
import io.github.velosobr.menulabs.app.orders.presentation.OrdersScreen
import io.github.velosobr.menulabs.app.orders.presentation.OrdersState
import io.github.velosobr.menulabs.app.respondJson
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.github.velosobr.menulabs.app.startTestApp
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.writeStringUtf8
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.koin.core.context.stopKoin

@OptIn(ExperimentalTestApi::class)
class OrdersTest {

    @AfterEach
    fun tearDown() = stopKoin()

    @Test
    fun `opens the store and shows an order as soon as it arrives`() = onPhone {
        val stream = ByteChannel(autoFlush = true)
        openApp { path ->
            when (path) {
                "/api/stores/$STORE/queue" -> respondJson(contractExample("order-queue"))
                "/api/stores/$STORE/order-changes/stream" -> respond(stream)
                else -> error("Unexpected request")
            }
        }
        waitForText("Pedidos")
        waitForText("Entrega, Centro")
        onNodeWithText("R$ 49,00", substring = true).assertExists()
        onNodeWithText("2 Copo de açaí", substring = true).assertExists()
        onNodeWithText("Pix a conferir", substring = true).assertExists()

        runBlocking { stream.writeStringUtf8(contractExample("order-changes-stream").jsonPrimitive.content) }

        waitForText("2 X-salada")
        onNodeWithText("R$ 44,00", substring = true).assertExists()
    }

    @Test
    fun `explains that the queue did not open, and tries again`() = onPhone {
        val failing = AtomicBoolean(true)
        openApp { path ->
            when {
                failing.get() -> respondJson(contractExample("problem-not-found"), HttpStatusCode.NotFound)
                path.endsWith("queue") -> respondJson(contractExample("order-queue-empty"))
                else -> respond(ByteChannel())
            }
        }
        waitForText("Não conseguimos abrir a fila")
        onNodeWithText("Não encontramos o que você procura.", substring = true).assertExists()

        failing.set(false)
        onNodeWithText("Tentar de novo").performClick()

        waitForText("Tudo em dia")
    }

    @Test
    fun `keeps the orders and says since when there is no connection`() = onPhone {
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(listOf(orderOf(7)), openingTime), openingTime), onAction = {}) }

        onNodeWithText("Sem conexão desde", substring = true).assertIsDisplayed()
        onNodeWithText("2 X-salada", substring = true).assertIsDisplayed()
    }

    @Test
    fun `says nothing about the connection while it works`() = onPhone {
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(listOf(orderOf(7)), null), openingTime), onAction = {}) }

        onNodeWithText("Sem conexão", substring = true).assertDoesNotExist()
    }

    @Test
    fun `shows how long ago the order came`() = onPhone {
        val now = MutableStateFlow(0)
        setContent {
            val minutes = produceState(0) { now.collect { value = it } }.value
            OrdersScreen(OrdersState(OrderFeedState.Following(listOf(orderOf(7)), null), openingTime + minutes.minutes), onAction = {})
        }

        for ((minutes, text) in listOf(-3 to "agora", 0 to "agora", 2 to "há 2 min", 60 to "há 1 h", 100 to "há 1 h 40 min")) {
            now.value = minutes
            waitForText(text)
        }
    }

    @Test
    fun `an order with a new status stays in the list`() = onPhone {
        val order = orderOf(7, status = OrderStatus.UNKNOWN)
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(listOf(order), null), openingTime), onAction = {}) }

        onNodeWithText("2 X-salada", substring = true).assertIsDisplayed()
        for (status in listOf("UNKNOWN", "Recebido")) onAllNodesWithText(status, substring = true).assertCountEquals(0)
    }

    @Test
    fun `says how each order is paid, and stays quiet about a method that it does not know`() = onPhone {
        val payment = MutableStateFlow(pendingCash)
        val fulfillment = MutableStateFlow(Fulfillment.PICKUP)
        setContent {
            val order = orderOf(7, payment = payment.collectAsState().value).copy(fulfillment = fulfillment.collectAsState().value)
            OrdersScreen(OrdersState(OrderFeedState.Following(listOf(order), null), openingTime), onAction = {})
        }
        val (pix, cash, card) = PaymentMethod.entries
        val texts = mapOf(
            pendingCash.copy(method = pix) to "Pix a conferir",
            pendingCash.copy(method = pix, status = PaymentStatus.CONFIRMED) to "Pix confirmado",
            pendingCash.copy(method = cash) to "Dinheiro na retirada",
            pendingCash.copy(method = cash, changeFor = 10_000) to "Dinheiro, troco para R$ 100,00",
            pendingCash.copy(method = card) to "Cartão na retirada",
            pendingCash.copy(method = pix, status = PaymentStatus.CONFIRMED, isRefundDue = true) to "Devolver R$ 44,00",
        )
        for ((next, text) in texts) {
            payment.value = next
            waitForText(text)
        }

        fulfillment.value = Fulfillment.DELIVERY
        for ((method, text) in listOf(cash to "Dinheiro na entrega", card to "Cartão na entrega")) {
            payment.value = pendingCash.copy(method = method)
            waitForText(text)
        }

        payment.value = pendingCash.copy(method = PaymentMethod.UNKNOWN)
        waitUntil { onAllNodesWithText("Cartão", substring = true).fetchSemanticsNodes().isEmpty() }
        onNodeWithText("2 X-salada", substring = true).assertIsDisplayed()
    }

    @Test
    fun `filters the orders, and offers only the filters that have some`() = onPhone {
        val actions = mutableListOf<OrdersAction>()
        val orders = listOf(orderOf(3), orderOf(2, status = OrderStatus.READY), orderOf(1, status = OrderStatus.UNKNOWN))
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(orders, null), openingTime, OrderFilter.READY), actions::add) }

        onNodeWithText("Prontos 1").assertIsSelected()
        onAllNodesWithText("2 X-salada", substring = true).assertCountEquals(1)
        onNodeWithText("Pronto", useUnmergedTree = true).assertExists()
        for (empty in listOf("Em andamento", "Devolver")) onNodeWithText(empty, substring = true).assertDoesNotExist()

        onNodeWithText("Todos 3").performClick()
        onNodeWithText("Novos 1").performClick()
        assertEquals(listOf(OrdersAction.OnFilterClick(OrderFilter.ALL), OrdersAction.OnFilterClick(OrderFilter.NEW)), actions)
    }

    @Test
    fun `another filter starts at the top, and stays in sight`() = onPhone {
        val filter = MutableStateFlow(OrderFilter.ALL)
        val refund = pendingCash.copy(isRefundDue = true)
        val orders = (40 downTo 1).map { orderOf(it, status = OrderStatus.entries[it % 5], payment = refund) }
        setContent {
            OrdersScreen(OrdersState(OrderFeedState.Following(orders, null), openingTime, filter.collectAsState().value), { filter.value = (it as OrdersAction.OnFilterClick).filter })
        }
        onNodeWithText("Devolver 40").performScrollTo().performClick()
        onNodeWithText("Devolver 40").assertIsSelected().assertIsDisplayed()

        onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        filter.value = OrderFilter.READY
        waitForIdle()
        onNodeWithText("39").assertIsDisplayed()
    }

    @Test
    fun `a new order is visible for who is at the top, and does not move who is reading below`() = onPhone {
        val orders = MutableStateFlow((30 downTo 1).map { orderOf(it) })
        setContent {
            val current = produceState(orders.value) { orders.collect { value = it } }.value
            OrdersScreen(OrdersState(OrderFeedState.Following(current, null), openingTime), onAction = {})
        }

        orders.value = (33 downTo 1).map { orderOf(it) }
        waitForIdle()
        onNodeWithText("33").assertIsDisplayed()

        onNode(hasScrollToIndexAction()).performScrollToIndex(12)
        onNodeWithText("21").assertIsDisplayed()
        orders.value = (34 downTo 1).map { orderOf(it) }
        waitForIdle()
        onNodeWithText("21").assertIsDisplayed()
        onNodeWithText("34").assertDoesNotExist()
    }

    @Test
    fun `a wide screen shows one line for each order`() = runDesktopComposeUiTest(width = 1024, height = 720) {
        val orders = listOf(orderOf(7).copy(items = listOf(OrderItem(1, "Suco"))), orderOf(6))
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(orders, null), openingTime), onAction = {}) }

        onNodeWithText("6").assertIsDisplayed()
        onAllNodesWithText("Cliente Exemplo", substring = true).assertCountEquals(3)
        onNodeWithText("1 Suco").assertIsDisplayed()
        onNodeWithText("2 X-salada", substring = true).assertDoesNotExist()
    }

    private fun onPhone(body: suspend ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 400, height = 800) { body() }

    private fun ComposeUiTest.openApp(
        answer: suspend MockRequestHandleScope.(String) -> HttpResponseData,
    ) {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            when (path) {
                "/api/auth/refresh" -> respondJson(contractExample("session-body"))
                "/api/account" -> respondJson(contractExample("account"))
                else -> answer(path)
            }
        }
        startTestApp(engine, FakeSecretStore("""{"refreshToken":"example","storeId":"$STORE"}"""))
        setContent { DashboardApp() }
    }

    private fun ComposeUiTest.waitForText(text: String) =
        waitUntilExactlyOneExists(hasText(text, substring = text != "Pedidos"), timeoutMillis = 10_000)
}
