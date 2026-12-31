package io.github.velosobr.menulabs.app.orders

import androidx.compose.runtime.produceState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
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
    fun `a new order is visible for who is at the top, and does not move who is reading below`() = onPhone {
        val orders = MutableStateFlow((30 downTo 1).map { orderOf(it) })
        setContent {
            val current = produceState(orders.value) { orders.collect { value = it } }.value
            OrdersScreen(OrdersState(OrderFeedState.Following(current, null), openingTime), onAction = {})
        }

        orders.value = (33 downTo 1).map { orderOf(it) }
        waitForIdle()
        onNodeWithText("33", substring = true).assertIsDisplayed()

        onNode(hasScrollToIndexAction()).performScrollToIndex(12)
        onNodeWithText("21", substring = true).assertIsDisplayed()
        orders.value = (34 downTo 1).map { orderOf(it) }
        waitForIdle()
        onNodeWithText("21", substring = true).assertIsDisplayed()
        onNodeWithText("34", substring = true).assertDoesNotExist()
    }

    @Test
    fun `a wide screen shows one line for each order`() = runDesktopComposeUiTest(width = 1024, height = 720) {
        setContent { OrdersScreen(OrdersState(OrderFeedState.Following(listOf(orderOf(7)), null), openingTime), onAction = {}) }

        onNodeWithText("Cliente Exemplo", substring = true).assertIsDisplayed()
        onNodeWithText("Retirada", substring = true).assertIsDisplayed()
        onNodeWithText("2 X-salada", substring = true).assertDoesNotExist()
    }

    private fun onPhone(body: suspend ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 400, height = 800) { body() }

    private fun ComposeUiTest.openApp(
        answer: suspend MockRequestHandleScope.(String) -> HttpResponseData,
    ) {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            if (path == "/api/auth/refresh") respondJson(contractExample("session-body")) else answer(path)
        }
        startTestApp(engine, FakeSecretStore("""{"refreshToken":"example","storeId":"$STORE"}"""))
        setContent { DashboardApp() }
    }

    private fun ComposeUiTest.waitForText(text: String) =
        waitUntilExactlyOneExists(hasText(text, substring = text != "Pedidos"), timeoutMillis = 10_000)
}
