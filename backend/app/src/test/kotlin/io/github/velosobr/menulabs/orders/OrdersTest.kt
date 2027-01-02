package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.sample.SampleMenu
import io.github.velosobr.menulabs.sample.SampleSettings
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderDraftItem
import io.github.velosobr.menulabs.shared.PaymentChoice
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.stores.StoreRegistration
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

@ActiveProfiles("local")
abstract class OrdersTest : BackendTest() {

    @Autowired
    private lateinit var storeRegistration: StoreRegistration

    @Autowired
    private lateinit var sampleSettings: SampleSettings

    @Autowired
    private lateinit var sampleMenu: SampleMenu

    protected val store: UUID = UUID.randomUUID()
    protected val otherStore: UUID = UUID.randomUUID()
    protected lateinit var ownerToken: String

    protected val newKey get() = RequestKey(UUID.randomUUID(), hash = ByteArray(32))

    protected val draft = OrderDraft(
        items = listOf(OrderDraftItem("x-salada", ProductSelection(), quantity = 1)),
        fulfillment = Fulfillment.PICKUP,
        payment = PaymentChoice(PaymentMethod.CARD),
    )

    @BeforeEach
    fun openStores() {
        ownerToken = signInAsOwnerOf()
        listOf(store, otherStore).map(::StoreId).forEach {
            storeRegistration.createStore(accountIdOf(ownerToken), "Pastel da Feira", slug = "loja-${it.value}".take(40), it)
            sampleSettings.saveIfNeverChanged(it)
            sampleMenu.createIfMissing(it)
        }
    }

    protected fun changeStatus(order: JsonNode, body: String, storeId: UUID = store, token: String? = ownerToken): RestTestClient.ResponseSpec =
        client.put().uri("/stores/$storeId/orders/${order["id"].asString()}/status").contentType(MediaType.APPLICATION_JSON)
            .headers { headers -> token?.let(headers::setBearerAuth) }
            .body(body).exchange()

    protected fun moveTo(order: JsonNode, status: String): JsonNode =
        changeStatus(order, """{"status":"$status"}""").json(expectedStatus = 200)

    protected fun openOrder(order: JsonNode): JsonNode = get("orders/${order["id"].asString()}").json(expectedStatus = 200)

    protected fun cursor(): String = get("queue").json(expectedStatus = 200)["cursor"].asString()

    protected fun placeOrder(storeId: UUID = store): JsonNode = post(orderRequest(), storeId).json(expectedStatus = 201)

    protected fun post(request: String, storeId: UUID = store, key: String? = "${UUID.randomUUID()}"): RestTestClient.ResponseSpec =
        client.post().uri("/stores/$storeId/orders").contentType(MediaType.APPLICATION_JSON)
            .headers { headers -> key?.let { headers.set("Idempotency-Key", it) } }
            .body(request).exchange()

    protected fun get(path: String, storeId: UUID = store): RestTestClient.ResponseSpec =
        client.get().uri("/stores/$storeId/$path").headers { it.setBearerAuth(ownerToken) }.exchange()

    protected fun RestTestClient.ResponseSpec.json(expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody
        return parse(requireNotNull(body))
    }

    protected fun parse(content: String): JsonNode = JsonMapper.shared().readTree(content)

    protected fun JsonNode.texts(field: String): List<String> = values().map { it[field].asString() }

    protected fun orderRequest(
        items: String = """[{"productId":"x-salada","quantity":2},{"productId":"suco-de-laranja","quantity":1}]""",
        payment: String = """{"method":"CASH","changeFor":6000}""",
        fulfillment: String = "PICKUP",
        expectedTotal: Long = 5200,
        name: String = "Marina Teste",
        phone: String = "+5511900000000",
    ) = """
        {"items":$items,"fulfillment":"$fulfillment","payment":$payment,"expectedTotal":$expectedTotal,
         "address":{"street":"Rua das Acácias","number":"10"},"customer":{"name":"$name","phone":"$phone"}}
    """
}
