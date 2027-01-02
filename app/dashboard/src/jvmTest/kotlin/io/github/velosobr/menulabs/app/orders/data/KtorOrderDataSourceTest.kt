package io.github.velosobr.menulabs.app.orders.data

import com.sun.net.httpserver.HttpServer
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.core.data.createApiClient
import io.github.velosobr.menulabs.app.core.data.createHttpEngine
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.domain.Address
import io.github.velosobr.menulabs.app.orders.domain.Cancellation
import io.github.velosobr.menulabs.app.orders.domain.CancellationReason
import io.github.velosobr.menulabs.app.orders.domain.ChangeRequest
import io.github.velosobr.menulabs.app.orders.domain.Customer
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderAction
import io.github.velosobr.menulabs.app.orders.domain.OrderChange
import io.github.velosobr.menulabs.app.orders.domain.OrderEvent
import io.github.velosobr.menulabs.app.orders.domain.OrderItem
import io.github.velosobr.menulabs.app.orders.domain.OrderQueue
import io.github.velosobr.menulabs.app.orders.domain.OrderSignal
import io.github.velosobr.menulabs.app.orders.domain.OrderSource
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.orders.domain.Payment
import io.github.velosobr.menulabs.app.orders.domain.PaymentMethod
import io.github.velosobr.menulabs.app.orders.domain.PaymentStatus
import io.github.velosobr.menulabs.app.orders.domain.SelectedOption
import io.github.velosobr.menulabs.app.respondJson
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.close
import io.ktor.utils.io.writeStringUtf8
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CountDownLatch
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

private val stream = contractExample("order-changes-stream").jsonPrimitive.content

@OptIn(ExperimentalCoroutinesApi::class)
class KtorOrderDataSourceTest {

    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun `reads the queue of the contract`() = runTest {
        val result = source { respondJson(contractExample("order-queue")) }.getQueue(STORE)

        val queue = assertInstanceOf(ApiResult.Success::class.java, result).value as OrderQueue
        assertEquals("c-1042", queue.cursor)
        assertEquals(
            Order(
                id = "order-128",
                version = 1,
                number = 128,
                source = OrderSource.STOREFRONT,
                status = OrderStatus.RECEIVED,
                nextStatuses = listOf(OrderStatus.ACCEPTED, OrderStatus.REJECTED),
                cancellation = null,
                placedAt = Instant.parse("2026-12-18T21:42:00Z"),
                customer = Customer("Cliente Exemplo", "+5511900000001"),
                fulfillment = Fulfillment.DELIVERY,
                address = Address("Rua das Flores", "25", "Casa 2", "Centro", reference = null),
                items = listOf(
                    OrderItem(
                        quantity = 2,
                        productName = "Copo de açaí",
                        variantName = "500 ml",
                        options = listOf("Granola", "Banana", "Morango", "Creme de avelã").map { SelectedOption(1, it) },
                        note = null,
                        total = 4400,
                    ),
                ),
                currency = "BRL",
                subtotal = 4400,
                deliveryFee = 500,
                total = 4900,
                payment = Payment(PaymentMethod.PIX, PaymentStatus.PENDING, listOf(PaymentStatus.CONFIRMED), changeFor = null, isRefundDue = false),
                trackingUrl = "https://menulabs.example/acai-do-brunao/orders/V7k2mQ9xT4bN8wR1cY6zLA",
                events = listOf(OrderEvent(Instant.parse("2026-12-18T21:42:00Z"), actor = null, OrderStatus.RECEIVED, paymentStatus = null)),
            ),
            queue.orders.first(),
        )
        assertEquals("/api/stores/$STORE/queue", requests.single().url.encodedPath)
    }

    @ParameterizedTest
    @CsvSource("'\"neighborhood\":\"Centro\"', '\"neighborhood\":null'", "'\"complement\":\"Casa 2\",\"neighborhood\":\"Centro\",\"reference\":null', '\"newField\":1'")
    fun `a delivery without the optional parts of the address does not hide the queue`(part: String, replacement: String) = runTest {
        val queue = contractExample("order-queue").toString()
        assertTrue(part in queue)

        val result = source { respondJson(Json.parseToJsonElement(queue.replace(part, replacement))) }.getQueue(STORE)

        val orders = (assertInstanceOf(ApiResult.Success::class.java, result).value as OrderQueue).orders
        assertEquals(2, orders.size)
        assertEquals("Rua das Flores" to null, orders.first().address?.let { it.street to it.neighborhood })
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            """ACCEPT               | status         | {"status":"ACCEPTED"}""",
            """PREPARE              | status         | {"status":"PREPARING"}""",
            """MARK_READY           | status         | {"status":"READY"}""",
            """SEND_OUT             | status         | {"status":"OUT_FOR_DELIVERY"}""",
            """RECEIVE_AND_COMPLETE | status         | {"status":"COMPLETED","confirmPayment":true}""",
            """COMPLETE             | status         | {"status":"COMPLETED"}""",
            """REJECT               | status         | {"status":"REJECTED","reason":"OTHER","reasonText":"Acabou o gás"}""",
            """CANCEL               | status         | {"status":"CANCELLED","reason":"OTHER","reasonText":"Acabou o gás"}""",
            """CONFIRM_PIX          | payment-status | {"status":"CONFIRMED"}""",
            """MARK_REFUNDED        | payment-status | {"status":"REFUNDED"}""",
        ],
    )
    fun `asks for each change the way the contract says`(action: OrderAction, route: String, body: String) = runTest {
        val cancellation = Cancellation(CancellationReason.OTHER, "Acabou o gás").takeIf { action.needsReason }
        val result = source { respondJson(contractExample("order-accepted")) }.changeOrder(STORE, ChangeRequest("order-128", 128, action, cancellation))

        assertEquals(OrderStatus.ACCEPTED, (assertInstanceOf(ApiResult.Success::class.java, result).value as Order).status)
        val request = requests.single()
        assertEquals("PUT /api/stores/$STORE/orders/order-128/$route", "${request.method.value} ${request.url.encodedPath}")
        assertEquals(body, (request.body as TextContent).text)
    }

    @Test
    fun `a refused change is a conflict, and is not sent again`() = runTest {
        val result = source { respondJson(contractExample("problem-invalid-transition"), HttpStatusCode.Conflict) }
            .changeOrder(STORE, ChangeRequest("order-128", 128, OrderAction.ACCEPT))

        assertEquals(ApiResult.Failure(ApiError.ORDER_CONFLICT), result)
        assertEquals(1, requests.size)
    }

    @Test
    fun `a change without an answer is not sent again`() = runTest {
        val result = source { throw IOException("lost") }.changeOrder(STORE, ChangeRequest("order-128", 128, OrderAction.ACCEPT))

        assertEquals(ApiResult.Failure(ApiError.NETWORK), result)
        assertEquals(1, requests.size)
    }

    @Test
    fun `reads one order`() = runTest {
        val result = source { respondJson(contractExample("order-refund-due")) }.getOrder(STORE, "order-128")

        val order = assertInstanceOf(ApiResult.Success::class.java, result).value as Order
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.REFUNDED), order.payment.nextStatuses)
        assertEquals("/api/stores/$STORE/orders/order-128", requests.single().url.encodedPath)
    }

    @Test
    fun `reads why an order ended and who changed it`() = runTest {
        val refundDue = contractExample("order-refund-due")
        val change = "event:order-change\ndata:{\"cursor\":\"12\",\"order\":$refundDue}\n\n"

        val order = source { respondStream(change) }.followChanges(STORE, "11").toList().changes().single().order

        assertEquals(Cancellation(CancellationReason.OTHER, "Faltou energia na loja"), order.cancellation)
        assertEquals(listOf(null, "Pessoa Exemplo", "Pessoa Exemplo", "Pessoa Exemplo"), order.events.map { it.actor })
        assertEquals(listOf(OrderStatus.RECEIVED, OrderStatus.ACCEPTED, null, OrderStatus.CANCELLED), order.events.map { it.orderStatus })
        assertEquals(PaymentStatus.CONFIRMED, order.events[2].paymentStatus)
    }

    @Test
    fun `reads the stream of the contract from the last cursor`() = runTest {
        val signals = source { respondStream(stream) }.followChanges(STORE, "11").toList()

        assertEquals(OrderSignal.RetryTime(1.seconds), signals[0])
        assertEquals(OrderSignal.Alive, signals[1])
        assertEquals("order-7" to "12", signals.changes().single().let { it.order.id to it.cursor })
        assertEquals(listOf(OrderSignal.Alive, OrderSignal.Ended(ApiError.NETWORK)), signals.takeLast(2))
        assertEquals("/api/stores/$STORE/order-changes/stream", requests.single().url.encodedPath)
        assertEquals("11", requests.single().headers["Last-Event-ID"])
        assertEquals("android/1.4.0", requests.single().headers["Client-Version"])
    }

    @Test
    fun `accepts new fields, statuses and events, and an erased customer`() = runTest {
        val renewed = stream
            .replace("\"status\":\"RECEIVED\",\"nextStatuses\"", "\"newField\":{},\"status\":\"NEW\",\"nextStatuses\"")
            .replace("\"fulfillment\":\"PICKUP\"", "\"fulfillment\":\"DRONE\"")
            .replace(Regex("\"customer\":\\{.*?\\}"), "\"customer\":null")
        val signals = source { respondStream("event:news\ndata:{}\n\n$renewed") }.followChanges(STORE, "11").toList()

        val order = signals.changes().single().order
        assertEquals(OrderStatus.UNKNOWN, order.status)
        assertEquals(Fulfillment.UNKNOWN, order.fulfillment)
        assertEquals(null, order.customerName)
    }

    @ParameterizedTest
    @CsvSource("[ACCEPTED], false, true", "[], false, false", "[], true, true")
    fun `an order is open while there is something to do`(next: String, refundDue: Boolean, isOpen: Boolean) = runTest {
        val statuses = if (next == "[]") "[]" else "[\"ACCEPTED\"]"
        val change = stream
            .replace("\"nextStatuses\":[\"ACCEPTED\",\"REJECTED\"]", "\"nextStatuses\":$statuses")
            .replace("\"refundDue\":false", "\"refundDue\":$refundDue")

        val signals = source { respondStream(change) }.followChanges(STORE, "11").toList()

        assertEquals(isOpen, signals.changes().single().order.isOpen)
    }

    @Test
    fun `an event that was cut is not an order`() = runTest {
        val signals = source { respondStream(stream.substringBefore("\n\n:waiting")) }.followChanges(STORE, "11").toList()

        assertEquals(emptyList<OrderChange>(), signals.changes())
        assertEquals(OrderSignal.Ended(ApiError.NETWORK), signals.last())
    }

    @Test
    fun `an unreadable order ends the stream without showing its content`() = runTest {
        val signals = source { respondStream(stream.replace("\"version\":1,", "")) }.followChanges(STORE, "11").toList()

        assertEquals(emptyList<OrderChange>(), signals.changes())
        assertEquals(OrderSignal.Ended(ApiError.INVALID_RESPONSE), signals.last())
        assertFalse(signals.toString().contains("Cliente Exemplo"))
    }

    @ParameterizedTest
    @CsvSource(
        "problem-cursor-expired, 410, , CURSOR_EXPIRED, 0",
        "problem-app-update-required, 410, , APP_UPDATE_REQUIRED, 0",
        "problem-service-unavailable, 503, 5, SERVICE_UNAVAILABLE, 5",
        "problem-too-many-requests, 429, 60, TOO_MANY_REQUESTS, 60",
    )
    fun `explains a refused stream, without repeating it`(
        example: String,
        status: Int,
        retryAfter: String?,
        error: ApiError,
        waitSeconds: Int,
    ) = runTest {
        val headers = retryAfter?.let { headersOf("Retry-After", it) } ?: headersOf()
        val signals = source { respond(contractExample(example).toString(), HttpStatusCode.fromValue(status), headers) }
            .followChanges(STORE, "11").toList()

        assertEquals(listOf(OrderSignal.Ended(error, waitSeconds.seconds)), signals)
        assertEquals(1, requests.size)
    }

    @Test
    fun `an unreachable server ends the stream, without repeating the request`() = runTest {
        val signals = source { throw IOException("unreachable") }.followChanges(STORE, "11").toList()

        assertEquals(listOf(OrderSignal.Ended(ApiError.NETWORK)), signals)
        assertEquals(1, requests.size)
    }

    @Test
    fun `gives up on a server that does not answer`() = runTest {
        val signals = source { awaitCancellation() }.followChanges(STORE, "11").toList()

        assertEquals(listOf(OrderSignal.Ended(ApiError.NETWORK)), signals)
        assertEquals(10_000, currentTime)
    }

    @Test
    fun `stays open for as long as there are signs of life, and ends after 10 seconds of silence`() = runTest {
        val body = ByteChannel(autoFlush = true)
        backgroundScope.launch {
            repeat(20) {
                body.writeStringUtf8(":waiting\n\n")
                delay(3.seconds)
            }
        }

        val signals = source { respond(body) }.followChanges(STORE, "11").toList()

        assertEquals(20, signals.count { it == OrderSignal.Alive })
        assertEquals(OrderSignal.Ended(ApiError.NETWORK), signals.last())
        assertEquals(67_000, currentTime)
    }

    @Test
    fun `a connection that breaks ends the stream`() = runTest {
        val body = ByteChannel(autoFlush = true)
        backgroundScope.launch {
            body.writeStringUtf8(":connected\n\n")
            delay(1.seconds)
            body.close(IOException("connection reset"))
        }

        val signals = source { respond(body) }.followChanges(STORE, "11").toList()

        assertEquals(listOf(OrderSignal.Alive, OrderSignal.Ended(ApiError.NETWORK)), signals)
    }

    @Test
    fun `the real engine delivers each change as it arrives`() = runBlocking {
        val received = CountDownLatch(1)
        val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        server.createContext("/api") { exchange ->
            exchange.sendResponseHeaders(200, 0)
            exchange.responseBody.write(stream.toByteArray())
            exchange.responseBody.flush()
            received.await()
            exchange.close()
        }
        server.start()
        try {
            val client = createApiClient("http://localhost:${server.address.port}/api", "desktop/0.1.0", createHttpEngine())

            val change = withTimeout(5.seconds) {
                KtorOrderDataSource(client).followChanges(STORE, "11").first { it is OrderSignal.Changed }
            }

            assertEquals("12", (change as OrderSignal.Changed).change.cursor)
        } finally {
            received.countDown()
            server.stop(0)
        }
    }

    private fun List<OrderSignal>.changes() = filterIsInstance<OrderSignal.Changed>().map { it.change }

    private fun TestScope.source(answer: MockRequestHandler): KtorOrderDataSource {
        val config = MockEngineConfig().apply {
            dispatcher = StandardTestDispatcher(testScheduler)
            reuseHandlers = true
            addHandler { request ->
                requests += request
                answer(request)
            }
        }
        return KtorOrderDataSource(createApiClient("https://api.example.com/api", "android/1.4.0", MockEngine(config)))
    }

    private fun MockRequestHandleScope.respondStream(text: String) =
        respond(text, HttpStatusCode.OK, headersOf("Content-Type", "text/event-stream"))
}
