package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.security.MessageDigest
import java.util.Base64

class OrderTrackingTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `each order has a random code of 128 bits`() {
        val codes = List(20) { placeOrder().code }

        assertEquals(20, codes.toSet().size)
        codes.forEach { code ->
            assertTrue(Regex("[A-Za-z0-9_-]{22}").matches(code)) { code }
            assertEquals(16, Base64.getUrlDecoder().decode(code).size)
        }
    }

    @Test
    fun `who has the code follows the order, without the data of the customer`() {
        val item = """[{"productId":"x-salada","quantity":2,"note":"para a Marina"},{"productId":"suco-de-laranja","quantity":1}]"""
        val order = post(orderRequest(items = item)).json(expectedStatus = 201)

        val tracked = follow(order.code).json(expectedStatus = 200)

        val expected = """
            {"storeId":"$store","trackingCode":"${order.code}","number":1,"status":"RECEIVED","cancellationReason":null,"fulfillment":"PICKUP","placedAt":${order["placedAt"]},
             "items":[{"productName":"X-salada","variantName":null,"quantity":2,"unitPrice":2200,"total":4400,"groups":[]},
                      {"productName":"Suco de laranja","variantName":null,"quantity":1,"unitPrice":800,"total":800,"groups":[]}],
             "currency":"BRL","subtotal":5200,"deliveryFee":0,"total":5200,
             "payment":{"method":"CASH","status":"PENDING","changeFor":6000}}
        """
        assertEquals(parse(expected), tracked)
    }

    @Test
    fun `who has the code sees why the order was cancelled, and not what the store wrote`() {
        val order = placeOrder()
        moveTo(order, "ACCEPTED")
        changeStatus(order, """{"status":"CANCELLED","reason":"OTHER","reasonText":"o forno da casa quebrou"}""").expectStatus().isOk

        val body = requireNotNull(follow(order.code).expectStatus().isOk.expectBody(String::class.java).returnResult().responseBody)

        assertEquals("OTHER", parse(body)["cancellationReason"].asString())
        assertTrue("forno" !in body && "Marina Teste" !in body) { body }
    }

    @Test
    fun `who has the code sees why the order was rejected`() {
        val order = placeOrder()
        changeStatus(order, """{"status":"REJECTED","reason":"ITEM_UNAVAILABLE"}""").expectStatus().isOk

        val tracked = follow(order.code).json(expectedStatus = 200)

        assertEquals(listOf("REJECTED", "ITEM_UNAVAILABLE"), listOf("status", "cancellationReason").map { tracked[it].asString() })
    }

    @Test
    fun `the code shows the order as it is now`() {
        val code = placeOrder().code
        storeTransactions.inStore(StoreId(store)) { jdbcClient.sql("UPDATE orders.orders SET status = 'READY'").update() }

        assertEquals("READY", follow(code).json(expectedStatus = 200)["status"].asString())
    }

    @Test
    fun `each code opens only its order, also when two stores have the same number`() {
        val first = placeOrder()
        val other = placeOrder(otherStore)
        assertEquals(first["number"], other["number"])

        assertEquals(listOf("$store", "$otherStore"), listOf(first, other).map { follow(it.code).json(expectedStatus = 200)["storeId"].asString() })
    }

    @Test
    fun `what is not a code finds nothing`() {
        val order = placeOrder()
        val code = order.code

        val attempts = listOf(order["id"].asString(), "1", code.dropLast(1), code + "A", code.reversed(), "A".repeat(22), "A".repeat(5000))
        attempts.forEach { assertEquals("NOT_FOUND", follow(it).json(expectedStatus = 404)["code"].asString()) }
    }

    @Test
    fun `the table that everyone may read opens no order`() {
        val code = placeOrder().code

        val rows = jdbcClient.sql("SELECT t::text FROM orders.tracking_codes t").query(String::class.java).list().filterNotNull()

        assertTrue(rows.isNotEmpty())
        assertTrue(rows.none { code in it })
        val hash = Base64.getUrlEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(code.toByteArray()))
        follow(hash).expectStatus().isNotFound
    }

    private val JsonNode.code: String get() = this["trackingCode"].asString()

    private fun follow(code: String): RestTestClient.ResponseSpec = client.get().uri("/storefront/orders/$code").exchange()
}
