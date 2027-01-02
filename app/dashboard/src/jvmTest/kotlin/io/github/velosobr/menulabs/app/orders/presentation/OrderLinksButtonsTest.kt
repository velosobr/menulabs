package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.LocalHasMapApps
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.pendingCash
import io.github.velosobr.menulabs.app.waitForText
import java.net.URLDecoder
import kotlinx.io.IOException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

private val delivery = orderOf(148).copy(
    fulfillment = Fulfillment.DELIVERY,
    address = Address("Rua das Acácias", "120", "Apto 32", "Jardim América", reference = null),
)
private val paidPix = Payment(PaymentMethod.PIX, PaymentStatus.CONFIRMED, changeFor = null, isRefundDue = true)

@OptIn(ExperimentalTestApi::class)
class OrderLinksButtonsTest {

    private val opened = mutableListOf<String>()
    private var refuses: (String) -> Exception? = { null }
    private val system = object : UriHandler {
        override fun openUri(uri: String) {
            refuses(uri)?.let { throw it }
            opened += uri
        }
    }

    @Test
    fun `the chat opens with what is happening to the order`() {
        val pix = pendingCash.copy(method = PaymentMethod.PIX)
        val cancelled = delivery.copy(status = OrderStatus.CANCELLED, payment = paidPix)
        val messages = listOf(
            delivery to "Recebemos o seu pedido 148. Já vamos conferir.",
            delivery.copy(status = OrderStatus.ACCEPTED) to "Seu pedido 148 foi aceito. Já vamos começar o preparo.",
            delivery.copy(status = OrderStatus.ACCEPTED, payment = pix) to "Seu pedido 148 foi aceito. Assim que o Pix cair, começamos o preparo.",
            delivery.copy(status = OrderStatus.PREPARING) to "Seu pedido 148 está em preparo.",
            delivery.copy(status = OrderStatus.READY) to "Seu pedido 148 está pronto e logo sai para entrega.",
            orderOf(148, status = OrderStatus.READY) to "Seu pedido 148 está pronto. Pode vir buscar.",
            delivery.copy(status = OrderStatus.OUT_FOR_DELIVERY) to "Seu pedido 148 saiu para entrega.",
            delivery.copy(status = OrderStatus.COMPLETED) to "Seu pedido 148 foi entregue. Obrigado pela preferência!",
            delivery.copy(status = OrderStatus.REJECTED, cancellation = Cancellation(CancellationReason.ITEM_UNAVAILABLE, null)) to
                "Não vamos conseguir atender o seu pedido 148. Um item não está disponível.",
            cancelled.copy(cancellation = Cancellation(CancellationReason.OTHER, "Cliente grosseiro")) to "Seu pedido 148 foi cancelado. Vamos devolver R$ 44,00.",
            delivery.copy(status = OrderStatus.UNKNOWN) to "Estamos cuidando do seu pedido 148.",
        )
        for ((order, message) in messages) showing(order) { onNodeWithText("WhatsApp").performClick() }

        assertEquals(
            messages.map { (_, message) -> "https://wa.me/5511900000001?text=Oi! $message Acompanhe aqui: https://menulabs.example/brasa-27/orders/code-148" },
            opened.map { URLDecoder.decode(it, Charsets.UTF_8) },
        )
    }

    @Test
    fun `the map of a phone opens in its application, or in the browser without one`() {
        showing(delivery, hasMapApps = true) { onNodeWithText("Mapa").performClick() }
        refuses = { uri -> IllegalArgumentException(uri).takeIf { uri.startsWith("geo:") } }
        showing(delivery, hasMapApps = true) { onNodeWithText("Mapa").performClick() }

        assertEquals(listOf("geo", "https"), opened.map { it.substringBefore(":") })
    }

    @ParameterizedTest
    @ValueSource(strings = ["WhatsApp", "Mapa"])
    fun `says that nothing could be opened, and goes on`(button: String) {
        for (failure in listOf(IllegalArgumentException("phone"), UnsupportedOperationException(), IOException())) {
            refuses = { failure }
            showing(delivery) {
                onNodeWithText(button).performClick()
                waitForText("Não foi possível abrir", isWhole = false)
                onNodeWithText("Pedido 148").assertExists()
            }
        }
    }

    @Test
    fun `there is no button without a phone or without an address`() {
        showing(delivery.copy(customer = Customer("Balcão", phone = null), address = null)) {
            onNodeWithText("WhatsApp").assertDoesNotExist()
            onNodeWithText("Mapa").assertDoesNotExist()
        }
        showing(orderOf(148)) {
            onNodeWithText("WhatsApp").assertExists()
            onNodeWithText("Mapa").assertDoesNotExist()
        }
    }

    private fun showing(order: Order, hasMapApps: Boolean = false, check: ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 400, height = 1600) {
        setContent {
            CompositionLocalProvider(LocalUriHandler provides system, LocalHasMapApps provides hasMapApps) {
                DashboardTheme {
                    OrdersScreen(OrdersState(OrderFeedState.Following(listOf(order), null), openingTime, openOrderId = order.id, seenIds = setOf(order.id)), onAction = {})
                }
            }
        }
        check()
    }
}
