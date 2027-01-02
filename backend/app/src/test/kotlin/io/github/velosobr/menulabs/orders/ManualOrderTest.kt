package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.catalog.CatalogTest
import io.github.velosobr.menulabs.catalog.simpleProduct
import io.github.velosobr.menulabs.stores.allWeek
import io.github.velosobr.menulabs.stores.area
import io.github.velosobr.menulabs.stores.byNeighborhood
import io.github.velosobr.menulabs.stores.fulfillment
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.util.UUID

private const val PHONE = "+5511900000000"

@ActiveProfiles("local")
class ManualOrderTest : CatalogTest() {

    private lateinit var category: String
    private lateinit var soup: String

    /** The store never opens, and its minimum is above the price of the soup. */
    @BeforeEach
    fun openRestaurant() {
        category = createCategory("Sopas")
        soup = createProduct(category, simpleProduct()).id
        val settings = fulfillment(byNeighborhood(area("centro", "Centro", 400)), pickupEnabled = true, minimumOrder = 5000)
        manage(HttpMethod.PUT, "fulfillment", """{"version":1,"fulfillment":$settings}""").expectStatus().isOk
        manage(HttpMethod.PUT, "payment", """{"version":1,"payment":{"methods":["CASH","CARD"],"pix":null}}""").expectStatus().isOk
    }

    @Test
    fun `a closed store registers an order, which starts as accepted and reaches the queue`() {
        val order = registerOrder().json(expectedStatus = 201)

        assertEquals(listOf("MANUAL", "ACCEPTED"), listOf("source", "status").map { order[it].asString() })
        assertEquals(listOf(1, 2, 1800), listOf("number", "version", "total").map { order[it].asInt() })
        assertEquals(listOf(order), queue())
        val changes = manage(HttpMethod.GET, "order-changes?after=0").json(expectedStatus = 200)["changes"]
        assertEquals(listOf(order), changes.values().map { it["order"] })
    }

    @Test
    fun `a paused store registers an order, and still refuses the customers`() {
        manage(HttpMethod.PUT, "hours", """{"version":1,"hours":$allWeek}""").expectStatus().isOk
        manage(HttpMethod.PUT, "pause", """{"paused":true}""").expectStatus().isOk

        registerOrder().expectStatus().isCreated

        assertEquals(listOf("STORE_PAUSED"), codesOf(post("/stores/$store/orders", request())))
    }

    @Test
    fun `a delivery below the minimum is registered, with the fee and the address`() {
        val order = registerOrder(delivery = "centro", expectedTotal = 2200).json(expectedStatus = 201)

        assertEquals(listOf(400, 2200), listOf("deliveryFee", "total").map { order[it].asInt() })
        assertEquals("Centro", order["address"]["neighborhood"].asString())
    }

    @Test
    fun `the phone is optional only for the store`() {
        val order = registerOrder(phone = null).json(expectedStatus = 201)

        assertEquals(parse("""{"name":"Cliente do balcão","phone":null}"""), order["customer"])
        assertEquals(listOf(order), queue())
        post("/stores/$store/orders", request(phone = null)).expectStatus().isBadRequest
        registerOrder(phone = "11900000000").expectStatus().isBadRequest
    }

    @Test
    fun `only what is on the menu is sold, at its price`() {
        val soldOut = createProduct(category, simpleProduct("Caldo verde")).id
        manage(HttpMethod.PUT, "menu/availability", """{"targets":[{"productId":"$soldOut"}],"available":false}""").expectStatus().isNoContent

        assertEquals(listOf("PRODUCT_UNAVAILABLE"), codesOf(registerOrder(productId = "bolo-do-dia")))
        assertEquals(listOf("PRODUCT_UNAVAILABLE"), codesOf(registerOrder(productId = soldOut)))
        assertEquals(listOf("TOTAL_CHANGED"), codesOf(registerOrder(expectedTotal = 1000)))
        assertEquals(listOf("NEIGHBORHOOD_NOT_SERVED"), codesOf(registerOrder(delivery = "porto", expectedTotal = 2200)))
        assertEquals(listOf("PAYMENT_METHOD_NOT_AVAILABLE"), codesOf(registerOrder(payment = "PIX")))
        assertEquals(emptyList<JsonNode>(), queue())
    }

    @Test
    fun `a delivery without an address is refused`() {
        val problem = post(path(), request(delivery = "centro", expectedTotal = 2200).replace("\"address\":{", "\"other\":{"), owner).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"address"}]"""), problem["errors"])
    }

    @Test
    fun `the same key registers one order, and does not repeat an order of the storefront`() {
        manage(HttpMethod.PUT, "hours", """{"version":1,"hours":$allWeek}""").expectStatus().isOk
        val (manual, storefront) = List(2) { "${UUID.randomUUID()}" }
        post("/stores/$store/orders", request(), key = storefront).expectStatus().isCreated

        val orders = List(2) { registerOrder(key = manual).json(expectedStatus = 201) }

        assertEquals(1, orders.toSet().size)
        assertEquals("IDEMPOTENCY_KEY_REUSED", registerOrder(key = storefront).code(expectedStatus = 422))
        assertEquals(listOf("STOREFRONT", "MANUAL"), queue().map { it["source"].asString() })
    }

    @Test
    fun `only who belongs to the store registers an order`() {
        assertEquals("UNAUTHORIZED", registerOrder(accessToken = null).code(expectedStatus = 401))
        val (stranger, unknown) = listOf(store, "${UUID.randomUUID()}").map { post(path(it), request(), openAccount()).json(expectedStatus = 404) }

        assertEquals(unknown, stranger)
        assertTrue(queue().isEmpty())
    }

    private fun path(storeId: String = store) = "/stores/$storeId/manual-orders"

    private fun registerOrder(
        productId: String = soup,
        delivery: String? = null,
        phone: String? = PHONE,
        payment: String = "CASH",
        expectedTotal: Long = 1800,
        accessToken: String? = owner,
        key: String = "${UUID.randomUUID()}",
    ): RestTestClient.ResponseSpec = post(path(), request(productId, delivery, phone, payment, expectedTotal), accessToken, key)

    private fun request(
        productId: String = soup,
        delivery: String? = null,
        phone: String? = PHONE,
        payment: String = "CASH",
        expectedTotal: Long = 1800,
    ) = """
        {"items":[{"productId":"$productId","options":[],"quantity":1}],"fulfillment":"${if (delivery == null) "PICKUP" else "DELIVERY"}",
         "neighborhoodId":${delivery?.let { "\"$it\"" }},"address":{"street":"Rua das Acácias","number":"10"},
         "payment":{"method":"$payment"},"expectedTotal":$expectedTotal,
         "customer":{"name":"Cliente do balcão","phone":${phone?.let { "\"$it\"" }}}}
    """

    private fun codesOf(answer: RestTestClient.ResponseSpec): List<String> =
        answer.json(expectedStatus = 422)["errors"].values().map { it["code"].asString() }

    private fun queue(): List<JsonNode> = manage(HttpMethod.GET, "queue").json(expectedStatus = 200)["orders"].values().toList()
}
