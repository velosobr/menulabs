package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.CUSTOMER_NAME
import io.github.velosobr.menulabs.bff.CUSTOMER_PHONE
import io.github.velosobr.menulabs.bff.ORDER_ID
import io.github.velosobr.menulabs.bff.backendOrder
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.MediaType
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

private const val ITEM = """{"productId":"x-salada","options":[],"quantity":2}"""

class OrderPlacementTest : BffTest() {

    private val jsonMapper = JsonMapper()
    private val idempotencyKey = UUID.randomUUID().toString()

    @Test
    fun `an order goes to the store of the address, and the answer follows the contract`() {
        backend.answer = { it.respond(201, backendOrder()) }

        val answer = place(order(), expectedStatus = 201)

        ClientContract.assertFollows("TrackedOrder", answer)
        val tracked = jsonMapper.readTree(answer)
        assertEquals("https://menulabs.example/forno-da-vila/orders/$ORDER_ID", tracked["trackingUrl"].asString())
        assertEquals("Rua das Palmeiras", tracked["pickupAddress"]["street"].asString())
        assertEquals("Forno da Vila", tracked["store"]["name"].asString())
        assertEquals(listOf(1, 4400, 5000), listOf(tracked["number"], tracked["total"], tracked["payment"]["changeFor"]).map { it.asInt() })

        val sent = backend.requests.single()
        assertEquals("/stores/${sampleStore.id}/orders", sent.path)
        assertEquals(listOf(idempotencyKey), sent.headers["Idempotency-key"])
        assertEquals(
            jsonMapper.readTree(
                """
                {"items":[{"productId":"x-salada","quantity":2}],"fulfillment":"PICKUP","payment":{"method":"CASH","changeFor":5000},
                "expectedTotal":4400,"customer":{"name":"$CUSTOMER_NAME","phone":"$CUSTOMER_PHONE"}}
                """,
            ),
            jsonMapper.readTree(sent.body),
        )
    }

    @Test
    fun `the answer does not say who bought`() {
        backend.answer = { it.respond(201, backendOrder()) }

        val answer = place(order(), expectedStatus = 201)

        assertFalse(answer.contains(CUSTOMER_NAME) || answer.contains(CUSTOMER_PHONE)) { answer }
    }

    @Test
    fun `every broken rule reaches the customer`() {
        val problem = """{"status":422,"title":"Unprocessable Content","code":"RULE_VIOLATION","errors":[
            {"code":"PRODUCT_UNAVAILABLE","path":"items[0].productId"},
            {"code":"PAYMENT_METHOD_NOT_AVAILABLE","path":"payment.method"}]}"""
        backend.answer = { it.respond(422, problem, "application/problem+json") }

        assertProblem(place(order(), expectedStatus = 422), problem)
    }

    @Test
    fun `an unknown store is not found, and the backend is not called`() {
        val problem = place(order(), slug = "unknown", expectedStatus = 404)

        assertProblem(problem, """{"status":404,"title":"Not Found","code":"NOT_FOUND"}""")
        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun `what cannot be saved yet is refused, field by field`() {
        val items = """$ITEM,{"productId":"x-salada","variantId":"large","quantity":1,"note":"no onion",
            "options":[{"groupId":"extras","optionId":"bacon","quantity":1}]}"""

        val problem = place(order(items), expectedStatus = 400)

        assertProblem(
            problem,
            """{"status":400,"title":"Bad Request","code":"VALIDATION_FAILED","errors":[
                {"code":"INVALID_FIELD","path":"items[1].variantId"},
                {"code":"INVALID_FIELD","path":"items[1].options"},
                {"code":"INVALID_FIELD","path":"items[1].note"}]}""",
        )
        assertTrue(backend.requests.isEmpty())
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "not-a-uuid"])
    fun `an order without a valid key is refused`(key: String) {
        val problem = place(order(), key = key.ifEmpty { null }, expectedStatus = 400)

        assertProblem(problem, """{"status":400,"title":"Bad Request","code":"BAD_REQUEST"}""")
        assertTrue(backend.requests.isEmpty())
    }

    private fun order(items: String = ITEM) = """
        {"items":[$items],"fulfillment":"PICKUP","payment":{"method":"CASH","changeFor":5000},"expectedTotal":4400,
        "customer":{"name":"$CUSTOMER_NAME","phone":"$CUSTOMER_PHONE"}}
    """

    private fun place(body: String, slug: String = "forno-da-vila", key: String? = idempotencyKey, expectedStatus: Int): String =
        client.post().uri("/api/storefront/stores/{slug}/orders", slug)
            .contentType(MediaType.APPLICATION_JSON)
            .headers { headers -> key?.let { headers.set("Idempotency-Key", it) } }
            .body(body)
            .exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody!!

    private fun assertProblem(actual: String, expected: String) {
        ClientContract.assertFollows("Problem", actual)
        assertEquals(jsonMapper.readTree(expected), jsonMapper.readTree(actual))
    }
}
