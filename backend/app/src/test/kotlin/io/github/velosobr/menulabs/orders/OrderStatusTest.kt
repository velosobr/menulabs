package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.util.UUID

private val STATUSES = listOf("RECEIVED", "ACCEPTED", "PREPARING", "READY", "OUT_FOR_DELIVERY", "COMPLETED", "REJECTED", "CANCELLED")

private val ALLOWED_DELIVERY = mapOf(
    "RECEIVED" to setOf("ACCEPTED", "REJECTED"),
    "ACCEPTED" to setOf("PREPARING", "CANCELLED"),
    "PREPARING" to setOf("READY", "CANCELLED"),
    "READY" to setOf("OUT_FOR_DELIVERY", "CANCELLED"),
    "OUT_FOR_DELIVERY" to setOf("COMPLETED", "CANCELLED"),
)

private val ALLOWED_PICKUP = mapOf(
    "RECEIVED" to setOf("ACCEPTED", "REJECTED"),
    "ACCEPTED" to setOf("PREPARING", "CANCELLED"),
    "PREPARING" to setOf("READY", "CANCELLED"),
    "READY" to setOf("COMPLETED", "CANCELLED"),
    "OUT_FOR_DELIVERY" to setOf("COMPLETED", "CANCELLED"),
)

class OrderStatusTest : OrdersTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `a delivery goes through every status until it is completed`() {
        serveDeliveries()
        val order = post(orderRequest(fulfillment = "DELIVERY", expectedTotal = 5700)).json(expectedStatus = 201)

        runToCompletion(order, listOf("ACCEPTED", "PREPARING", "READY", "OUT_FOR_DELIVERY", "COMPLETED"), ALLOWED_DELIVERY)
    }

    @Test
    fun `a pickup goes through every status until it is completed`() {
        runToCompletion(placeOrder(), listOf("ACCEPTED", "PREPARING", "READY", "COMPLETED"), ALLOWED_PICKUP)
    }

    @TestFactory
    fun `only the allowed changes of status are accepted`(): List<DynamicTest> =
        listOf("DELIVERY" to ALLOWED_DELIVERY, "PICKUP" to ALLOWED_PICKUP).flatMap { (fulfillment, allowed) ->
            STATUSES.flatMap { from ->
                STATUSES.map { to ->
                    dynamicTest("$fulfillment from $from to $to") {
                        val order = placeOrder()
                        update("UPDATE orders.orders SET status = '$from', fulfillment = '$fulfillment', payment_status = 'CONFIRMED'", order)
                        val before = openOrder(order)
                        val cursor = cursor()

                        val answer = changeStatus(order, """{"status":"$to","reason":"ITEM_UNAVAILABLE"}""")

                        val accepted = to == from || to in allowed[from].orEmpty()
                        if (accepted) {
                            assertEquals(to, answer.json(expectedStatus = 200)["status"].asString())
                        } else {
                            val problem = answer.json(expectedStatus = 409)
                            assertEquals("ORDER_CONFLICT", problem["code"].asString())
                            assertEquals(parse("""[{"code":"INVALID_ORDER_TRANSITION","path":"status"}]"""), problem["errors"])
                        }
                        if (to == from || !accepted) {
                            assertEquals(before, openOrder(order))
                            assertEquals(cursor, cursor())
                        }
                    }
                }
            }
        }

    @Test
    fun `ending an order needs a reason`() {
        val received = placeOrder()
        val accepted = placeOrder()
        moveTo(accepted, "ACCEPTED")
        val before = listOf(received, accepted).map(::openOrder)
        val cursor = cursor()

        listOf(received to "REJECTED", accepted to "CANCELLED").forEach { (order, status) ->
            listOf(
                """{"status":"$status"}""" to "reason",
                """{"status":"$status","reason":"OTHER"}""" to "reasonText",
                """{"status":"$status","reason":"OTHER","reasonText":"   "}""" to "reasonText",
            ).forEach { (body, path) ->
                val problem = changeStatus(order, body).json(expectedStatus = 422)
                assertEquals("RULE_VIOLATION", problem["code"].asString())
                assertEquals(parse("""[{"code":"REASON_REQUIRED","path":"$path"}]"""), problem["errors"])
            }
            val long = changeStatus(order, """{"status":"$status","reason":"OTHER","reasonText":"${"a".repeat(201)}"}""").json(expectedStatus = 400)
            assertEquals(listOf("reasonText"), long["errors"].texts("path"))
            changeStatus(order, """{"status":"$status","reason":"BURNT"}""").expectStatus().isBadRequest
        }

        assertEquals(before, listOf(received, accepted).map(::openOrder))
        assertEquals(cursor, cursor())
        changeStatus(received, """{"status":"REJECTED","reason":"OTHER","reasonText":"${"a".repeat(200)}"}""").expectStatus().isOk
    }

    @Test
    fun `the reason and the written text stay with the order`() {
        val accepted = placeOrder()
        val cancelled = placeOrder()

        val kept = changeStatus(accepted, """{"status":"ACCEPTED","reason":"OTHER","reasonText":"acabou o queijo"}""").json(expectedStatus = 200)
        val ended = changeStatus(cancelled, """{"status":"REJECTED","reason":"OTHER","reasonText":"  acabou o queijo  "}""").json(expectedStatus = 200)

        assertTrue(kept["cancellation"].isNull) { "$kept" }
        assertTrue(kept["events"].values().all { it["reason"].isNull }) { "$kept" }
        assertEquals(parse("""{"reason":"OTHER","text":"acabou o queijo"}"""), ended["cancellation"])
        assertEquals("OTHER", ended["events"].values().last()["reason"].asString())
        assertTrue("queijo" !in ended["events"].toString()) { "${ended["events"]}" }
    }

    @Test
    fun `a Pix order is only prepared after the payment`() {
        val order = placeOrder()
        update("UPDATE orders.orders SET payment_method = 'PIX'", order)
        moveTo(order, "ACCEPTED")

        assertPaymentNotConfirmed(changeStatus(order, """{"status":"PREPARING"}"""))
        update("UPDATE orders.orders SET payment_status = 'CONFIRMED'", order)

        assertEquals("PREPARING", moveTo(order, "PREPARING")["status"].asString())
    }

    @Test
    fun `the store cannot receive a Pix with the conclusion`() {
        val order = placeOrder()
        update("UPDATE orders.orders SET payment_method = 'PIX', status = 'READY'", order)

        assertPaymentNotConfirmed(changeStatus(order, """{"status":"COMPLETED","confirmPayment":true}"""))

        assertEquals("PENDING", openOrder(order)["payment"]["status"].asString())
    }

    @Test
    fun `a cash order is prepared before the payment`() {
        val order = placeOrder()
        moveTo(order, "ACCEPTED")

        val preparing = moveTo(order, "PREPARING")

        assertEquals("PENDING", preparing["payment"]["status"].asString())
    }

    @Test
    fun `a cash order is completed only with its payment, in one change`() {
        val order = placeOrder()
        listOf("ACCEPTED", "PREPARING", "READY").forEach { moveTo(order, it) }
        assertPaymentNotConfirmed(changeStatus(order, """{"status":"COMPLETED"}"""))
        val before = openOrder(order)
        val cursor = cursor()

        val completed = changeStatus(order, """{"status":"COMPLETED","confirmPayment":true}""").json(expectedStatus = 200)

        assertEquals(before["version"].asInt() + 1, completed["version"].asInt())
        assertEquals(before["events"].size() + 2, completed["events"].size())
        assertEquals(1, get("order-changes?after=$cursor").json(expectedStatus = 200)["changes"].size())
    }

    @Test
    fun `the payment is only confirmed together with the conclusion`() {
        val order = placeOrder()

        val problem = changeStatus(order, """{"status":"ACCEPTED","confirmPayment":true}""").json(expectedStatus = 400)
        assertEquals(listOf("confirmPayment"), problem["errors"].texts("path"))

        moveTo(order, "ACCEPTED")
        changeStatus(order, """{"status":"COMPLETED","confirmPayment":true}""").expectStatus().isEqualTo(409)
        assertEquals("PENDING", openOrder(order)["payment"]["status"].asString())
    }

    @Test
    fun `a paid order that is cancelled has to be refunded`() {
        val order = placeOrder()
        update("UPDATE orders.orders SET payment_status = 'CONFIRMED'", order)
        moveTo(order, "ACCEPTED")

        val cancelled = changeStatus(order, """{"status":"CANCELLED","reason":"CUSTOMER_REQUEST"}""").json(expectedStatus = 200)

        assertEquals("CONFIRMED", cancelled["payment"]["status"].asString())
        assertTrue(cancelled["payment"]["refundDue"].asBoolean())
    }

    @Test
    fun `asking for the current status again changes nothing`() {
        val order = placeOrder()
        moveTo(order, "ACCEPTED")
        val cancelled = changeStatus(order, """{"status":"CANCELLED","reason":"OTHER","reasonText":"acabou o queijo"}""").json(expectedStatus = 200)
        val cursor = cursor()

        val again = changeStatus(order, """{"status":"CANCELLED","reason":"NOT_PAID","reasonText":"outro texto"}""").json(expectedStatus = 200)

        assertEquals(cancelled, again)
        assertEquals(parse("""{"reason":"OTHER","text":"acabou o queijo"}"""), again["cancellation"])
        assertEquals(cursor, cursor())
    }

    @Test
    fun `the order of another store is not found and does not change`() {
        val order = placeOrder()
        val stranger = signInAsOwnerOf()
        val unknown = parse("""{"id":"${UUID.randomUUID()}"}""")
        val cursor = cursor()
        val body = """{"status":"ACCEPTED"}"""

        val answers = listOf(
            changeStatus(order, body, storeId = otherStore),
            changeStatus(unknown, body),
            changeStatus(order, body, token = stranger),
            open(order, otherStore, ownerToken),
            open(unknown, store, ownerToken),
            open(order, store, stranger),
        ).map { it.json(expectedStatus = 404) }

        assertEquals(List(6) { parse("""{"status":404,"title":"Not Found","code":"NOT_FOUND"}""") }, answers)
        changeStatus(order, body, token = null).expectStatus().isUnauthorized
        open(order, store, token = null).expectStatus().isUnauthorized
        assertEquals(order, openOrder(order))
        assertEquals(cursor, cursor())
    }

    private fun runToCompletion(order: JsonNode, statuses: List<String>, allowed: Map<String, Set<String>>) {
        statuses.forEachIndexed { index, status ->
            val body = if (status == "COMPLETED") """{"status":"$status","confirmPayment":true}""" else """{"status":"$status"}"""

            val changed = changeStatus(order, body).json(expectedStatus = 200)

            assertEquals(status, changed["status"].asString())
            assertEquals(allowed[status].orEmpty(), changed["nextStatuses"].values().map { it.asString() }.toSet())
            assertEquals(index + 2, changed["version"].asInt())
        }

        val saved = openOrder(order)
        val events = saved["events"].values().toList()
        val member = listOf("MEMBER", "Marina Teste")
        val changes = (listOf("RECEIVED") + statuses).zipWithNext { from, to -> listOf(from, to, null, null) + member }
        val expected = listOf(listOf(null, "RECEIVED", null, null, "CUSTOMER", null)) + changes.dropLast(1) +
            listOf(listOf(null, null, "PENDING", "CONFIRMED") + member) + changes.takeLast(1)
        val fields = listOf("previousOrderStatus", "orderStatus", "previousPaymentStatus", "paymentStatus", "actor", "actorName")
        assertEquals(expected, events.map { event -> fields.map { field -> event[field].takeUnless { it.isNull }?.asString() } })
        val instants = events.map { Instant.parse(it["at"].asString()) }
        assertEquals(instants.sorted(), instants)
        assertTrue(get("queue").json(expectedStatus = 200)["orders"].values().none { it["id"] == order["id"] })
    }

    private fun assertPaymentNotConfirmed(answer: RestTestClient.ResponseSpec) {
        val problem = answer.json(expectedStatus = 409)
        assertEquals("ORDER_CONFLICT", problem["code"].asString())
        assertEquals(parse("""[{"code":"PAYMENT_NOT_CONFIRMED"}]"""), problem["errors"])
    }

    private fun open(order: JsonNode, storeId: UUID, token: String?) =
        client.get().uri("/stores/$storeId/orders/${order["id"].asString()}")
            .headers { headers -> token?.let(headers::setBearerAuth) }
            .exchange()

    private fun update(statement: String, order: JsonNode) {
        storeTransactions.inStore(StoreId(store)) {
            jdbcClient.sql("$statement WHERE id = ?").param(UUID.fromString(order["id"].asString())).update()
        }
    }

    private fun serveDeliveries() {
        val settings = """
            {"version":2,"fulfillment":{"delivery":{"mode":"FIXED","fee":500},"pickupEnabled":true,"minimumOrder":0,
             "address":{"street":"Rua das Palmeiras","number":"100","neighborhood":"Centro","city":"Cidade Exemplo","state":"SP"}}}
        """
        client.method(HttpMethod.PUT).uri("/stores/$store/fulfillment").headers { it.setBearerAuth(ownerToken) }
            .contentType(MediaType.APPLICATION_JSON).body(settings).exchange().expectStatus().isOk
    }
}
