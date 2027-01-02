package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

class RepeatedOrderTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var orderKeyRepository: OrderKeyRepository

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var requestKeys: RequestKeys

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private val key = "${UUID.randomUUID()}"

    @Test
    fun `the same key returns the same order`() {
        val first = post(orderRequest(), key = key).json(expectedStatus = 201)
        val again = post(orderRequest(), key = key).json(expectedStatus = 201)

        assertEquals(first, again)
        assertEquals(listOf(first), queue())
        assertEquals(2, placeOrder()["number"].asInt())
    }

    @Test
    fun `the order of the fields and the missing ones do not make another request`() {
        val item = """{"productId":"x-salada","quantity":1}"""
        val sameItem = """{ "note": null, "quantity": 1, "options": [], "variantId": null, "productId": "x-salada" }"""

        val orders = listOf(item, sameItem).map {
            post(orderRequest(items = "[$it]", payment = """{"method":"CARD"}""", expectedTotal = 2200), key = key).json(expectedStatus = 201)
        }

        assertEquals(1, orders.toSet().size)
    }

    @Test
    fun `what the client did not send stays out of the hash, so a new field does not break the retries`() {
        val request = jsonMapper.readValue(orderRequest(payment = """{"method":"CARD"}"""), PlaceOrderRequest::class.java)

        val expected = """
            STOREFRONT {"items":[{"productId":"x-salada","options":[],"quantity":2},{"productId":"suco-de-laranja","options":[],"quantity":1}],
            "fulfillment":"PICKUP","address":{"street":"Rua das Acácias","number":"10"},"payment":{"method":"CARD"},"expectedTotal":5200,
            "customer":{"name":"Marina Teste","phone":"+5511900000000"}}
        """.trimIndent().replace("\n", "")
        val hash = requestKeys.keyOf(UUID.randomUUID(), OrderSource.STOREFRONT, request).hash
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(expected.toByteArray()), hash)
    }

    @Test
    fun `requests that arrive together get the same order, and no number is lost`() {
        val together = 12
        val start = CyclicBarrier(together)
        val orders = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(together) {
                executor.submit(
                    Callable {
                        start.await()
                        post(orderRequest(), key = key).json(expectedStatus = 201)
                    },
                )
            }.map { it.get() }
        }

        assertEquals(1, orders.toSet().size)
        assertEquals(1, queue().size)
        assertEquals(2, placeOrder()["number"].asInt())
    }

    @Test
    fun `the saved order returns even when the store would refuse it now`() {
        val first = post(orderRequest(), key = key).json(expectedStatus = 201)
        manage("pause", """{"paused":true}""")
        manage("menu/availability", """{"targets":[{"productId":"x-salada"}],"available":false}""")

        assertEquals(first, post(orderRequest(), key = key).json(expectedStatus = 201))
        post(orderRequest()).expectStatus().isEqualTo(422)
    }

    @Test
    fun `the answer has the order as it is now`() {
        post(orderRequest(), key = key).expectStatus().isCreated
        storeTransactions.inStore(StoreId(store)) { jdbcClient.sql("UPDATE orders.orders SET status = 'ACCEPTED', version = 2").update() }

        assertEquals("ACCEPTED", post(orderRequest(), key = key).json(expectedStatus = 201)["status"].asString())
    }

    @Test
    fun `the answer does not say what the store wrote nor who rejected the order`() {
        val request = orderRequest(name = "Rafael Torres")
        val order = post(request, key = key).json(expectedStatus = 201)
        changeStatus(order, """{"status":"REJECTED","reason":"OTHER","reasonText":"o forno da casa quebrou"}""").expectStatus().isOk

        val again = post(request, key = key).json(expectedStatus = 201)

        assertEquals(parse("""{"reason":"OTHER","text":null}"""), again["cancellation"])
        assertEquals(emptyList<String>(), listOf("forno", "Marina Teste").filter { it in "$again" })
    }

    @Test
    fun `the same key with another content is refused, and shows nothing of the saved order`() {
        post(orderRequest(), key = key).expectStatus().isCreated

        val others = listOf(
            orderRequest(name = "Rafael Torres"),
            orderRequest(phone = "+5511900000001"),
            orderRequest(expectedTotal = 1),
            orderRequest(items = """[{"productId":"x-salada","quantity":1}]""", expectedTotal = 2200),
        )
        others.forEach {
            val problem = post(it, key = key).json(expectedStatus = 422)
            assertEquals(parse("""{"status":422,"title":"Unprocessable Content","code":"IDEMPOTENCY_KEY_REUSED"}"""), problem)
        }
        assertEquals(1, queue().size)
    }

    @Test
    fun `a refused order does not use the key`() {
        post(orderRequest(expectedTotal = 1), key = key).expectStatus().isEqualTo(422)

        assertEquals(1, post(orderRequest(), key = key).json(expectedStatus = 201)["number"].asInt())
    }

    @Test
    fun `the same key in another store is another order`() {
        val first = post(orderRequest(), key = key).json(expectedStatus = 201)
        val other = post(orderRequest(name = "Rafael Torres"), otherStore, key).json(expectedStatus = 201)

        assertNotEquals(first["id"], other["id"])
        assertEquals(listOf("Rafael Torres"), queue(otherStore).map { it["customer"]["name"].asString() })
    }

    @Test
    fun `a request that waits too long for the first one is refused, and can be repeated`() {
        storeTransactions.inStore(StoreId(store)) {
            orderKeyRepository.lockKey(StoreId(store), UUID.fromString(key))

            val started = System.nanoTime()
            assertEquals("REQUEST_IN_PROGRESS", post(orderRequest(), key = key).json(expectedStatus = 409)["code"].asString())
            assertEquals(true, (System.nanoTime() - started) / 1_000_000_000.0 in 2.5..4.5)
            post(orderRequest()).expectStatus().isCreated
            post(orderRequest(), otherStore, key).expectStatus().isCreated
        }

        post(orderRequest(), key = key).expectStatus().isCreated
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "not-a-uuid"])
    fun `an order without a valid key is refused`(key: String) {
        assertEquals("BAD_REQUEST", post(orderRequest(), key = key.ifEmpty { null }).json(expectedStatus = 400)["code"].asString())

        assertEquals(emptyList<JsonNode>(), queue())
    }

    private fun queue(storeId: UUID = store): List<JsonNode> = get("queue", storeId).json(expectedStatus = 200)["orders"].values().toList()

    private fun manage(path: String, body: String) {
        client.method(HttpMethod.PUT).uri("/stores/$store/$path").headers { it.setBearerAuth(ownerToken) }
            .contentType(MediaType.APPLICATION_JSON).body(body).exchange().expectStatus().is2xxSuccessful
    }
}
