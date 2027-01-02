package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderFeedState
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.SelectedOption
import io.github.velosobr.menulabs.app.orders.itemOf
import io.github.velosobr.menulabs.app.orders.openingTime
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.pendingPix
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private val delivery = orderOf(148, payment = pendingPix).copy(
    fulfillment = Fulfillment.DELIVERY,
    customer = Customer("Marina Souza", "+5516991234567"),
    address = Address("Rua das Acácias", "120", "Apto 32", "Jardim América", reference = null),
    items = listOf(
        OrderItem(1, "Duplo bacon", "180 g", listOf(SelectedOption(1, "Ao ponto"), SelectedOption(2, "Cheddar")), note = "Molho separado", total = 4090),
        itemOf("Fritas da casa", total = 1890),
    ),
    subtotal = 5980,
    deliveryFee = 500,
    total = 6480,
)

@OptIn(ExperimentalTestApi::class)
class OrderDetailsTest {

    @Test
    fun `shows who ordered, where it goes and everything that was bought`() = showing(delivery) {
        assertShown(
            "Hoje, ", "Marina Souza", "(16) 99123-4567", "Rua das Acácias, 120, Apto 32\nJardim América",
            "1 Duplo bacon", "180 g, Ao ponto, 2 Cheddar", "Observação", "Molho separado", "R$ 40,90", "1 Fritas da casa", "R$ 18,90",
            "Subtotal", "R$ 59,80", "Entrega", "R$ 5,00", "Total", "R$ 64,80",
        )
    }

    @Test
    fun `a pickup has no address and no fee`() = showing(delivery.copy(fulfillment = Fulfillment.PICKUP, address = null, deliveryFee = 0)) {
        assertShown("Retirada na loja", "Retirada", "Grátis")
    }

    @Test
    fun `opens without what the customer did not give, or asked to erase`() {
        showing(delivery.copy(customer = Customer("Balcão", phone = null), address = Address("Rua A", "s/n", " ", null, "Portão azul"))) {
            assertShown("Balcão", "Rua A, s/n\nReferência: Portão azul")
            onNodeWithText("(", substring = true).assertDoesNotExist()
        }
        showing(delivery.copy(customer = null, address = null)) {
            assertShown("Cliente")
            onAllNodesWithText("Entrega").assertCountEquals(2)
        }
    }

    @Test
    fun `says what to do about the payment`() {
        val cash = pendingPix.copy(method = PaymentMethod.CASH)
        val check = "Confira R$ 64,80 no extrato do seu banco, não no comprovante enviado pelo cliente."
        val cases = listOf(
            delivery to listOf("Pix", "A receber", check),
            delivery.copy(status = OrderStatus.ACCEPTED) to listOf("$check O preparo começa depois da confirmação."),
            delivery.copy(payment = pendingPix.copy(status = PaymentStatus.CONFIRMED)) to listOf("Pix", "Confirmado"),
            delivery.copy(payment = cash.copy(changeFor = 10_000)) to listOf("Dinheiro", "Levar R$ 35,20 de troco para R$ 100,00."),
            delivery.copy(payment = cash.copy(changeFor = 10_000), fulfillment = Fulfillment.PICKUP) to listOf("Separar R$ 35,20 de troco para R$ 100,00."),
            delivery.copy(payment = pendingPix.copy(method = PaymentMethod.CARD)) to listOf("Cartão", "Levar a maquininha."),
            delivery.copy(status = OrderStatus.CANCELLED, payment = pendingPix.copy(status = PaymentStatus.CONFIRMED, isRefundDue = true)) to
                listOf("Devolver", "Devolva R$ 64,80 pelo seu banco. A MenuLabs não movimenta o dinheiro."),
            delivery.copy(payment = pendingPix.copy(status = PaymentStatus.REFUNDED)) to listOf("Devolvido"),
            delivery.copy(payment = pendingPix.copy(method = PaymentMethod.UNKNOWN)) to listOf("Pagamento", "A receber"),
        )
        for ((order, texts) in cases) showing(order) { assertShown(*texts.toTypedArray()) }
    }

    @Test
    fun `stays quiet about the change when there is none, and about the bank after the payment`() {
        showing(delivery.copy(payment = pendingPix.copy(method = PaymentMethod.CASH, changeFor = 6480))) {
            onNodeWithText("troco", substring = true).assertDoesNotExist()
        }
        showing(delivery.copy(payment = pendingPix.copy(status = PaymentStatus.CONFIRMED))) {
            onNodeWithText("extrato", substring = true).assertDoesNotExist()
        }
    }

    @Test
    fun `tells who did each thing, and leaves out what it does not know`() = showing(
        delivery.copy(
            status = OrderStatus.CANCELLED,
            cancellation = Cancellation(CancellationReason.CUSTOMER_REQUEST, text = null),
            events = listOf(
                statusEvent(OrderStatus.RECEIVED, actor = null),
                statusEvent(OrderStatus.ACCEPTED),
                OrderEvent(openingTime, "Beatriz", orderStatus = null, PaymentStatus.CONFIRMED),
                statusEvent(OrderStatus.UNKNOWN),
                statusEvent(OrderStatus.PREPARING, "João"),
                statusEvent(OrderStatus.READY, "João"),
                statusEvent(OrderStatus.OUT_FOR_DELIVERY),
                statusEvent(OrderStatus.CANCELLED),
            ),
        ),
    ) {
        assertShown(
            "Pedido recebido pelo site", "Aceito por Beatriz", "Pix confirmado por Beatriz", "Preparo iniciado por João", "Pronto, por João",
            "Saiu para entrega, por Beatriz", "Cancelado por Beatriz: pedido do cliente",
        )
        onAllNodesWithText("por ", substring = true).assertCountEquals(6)
        onNodeWithText("UNKNOWN", substring = true).assertDoesNotExist()
    }

    @Test
    fun `tells the reason that the store wrote, and an order that it registered`() = showing(
        delivery.copy(
            source = OrderSource.MANUAL,
            status = OrderStatus.REJECTED,
            cancellation = Cancellation(CancellationReason.OTHER, "Acabou o gás"),
            events = listOf(statusEvent(OrderStatus.RECEIVED), statusEvent(OrderStatus.REJECTED)),
        ),
    ) {
        assertShown("Pedido lançado por Beatriz", "Recusado por Beatriz: Acabou o gás")
    }

    private fun statusEvent(status: OrderStatus, actor: String? = "Beatriz") = OrderEvent(openingTime, actor, status, paymentStatus = null)

    private fun ComposeUiTest.assertShown(vararg texts: String) {
        for (text in texts) {
            val nodes = onAllNodesWithText(text, substring = text.endsWith(" ")).fetchSemanticsNodes()
            assertTrue(nodes.isNotEmpty()) { "\"$text\" is not on the screen" }
        }
    }

    private fun showing(order: Order, check: ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 400, height = 2000) {
        val state = OrdersState(OrderFeedState.Following(listOf(order), null), openingTime)
        setContent { DashboardTheme { OrderDetails(order, state, hasNumber = false, onFailure = {}) } }
        check()
    }
}
