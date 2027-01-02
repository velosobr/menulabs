package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.CUSTOMER_NAME
import io.github.velosobr.menulabs.bff.CUSTOMER_PHONE
import io.github.velosobr.menulabs.bff.MEMBER_NAME
import io.github.velosobr.menulabs.bff.TRACKING_CODE
import io.github.velosobr.menulabs.bff.WRITTEN_REASON
import io.github.velosobr.menulabs.bff.backendCancelledOrder
import io.github.velosobr.menulabs.bff.backendDelivery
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
        assertEquals("https://menulabs.example/forno-da-vila/orders/$TRACKING_CODE", tracked["trackingUrl"].asString())
        assertEquals("Rua das Palmeiras", tracked["pickupAddress"]["street"].asString())
        assertEquals("Forno da Vila", tracked["store"]["name"].asString())
        assertEquals(listOf(1, 4400, 5000), listOf(tracked["number"], tracked["total"], tracked["payment"]["changeFor"]).map { it.asInt() })

        val sent = backend.requests.single()
        assertEquals("/stores/${sampleStore.id}/orders", sent.path)
        assertEquals(listOf(idempotencyKey), sent.headers["Idempotency-key"])
        assertEquals(
            jsonMapper.readTree(
                """
                {"items":[{"productId":"x-salada","variantId":null,"options":[],"quantity":2,"note":null}],"fulfillment":"PICKUP",
                "neighborhoodId":null,"address":null,"payment":{"method":"CASH","changeFor":5000},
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
    fun `everything that the customer chose and typed reaches the backend`() {
        backend.answer = { it.respond(201, backendDelivery()) }
        val request = """
            {"items":[{"productId":"tapioca","variantId":"grande","quantity":2,"note":"Sem açúcar",
                "options":[{"groupId":"recheios","optionId":"queijo","quantity":1},{"groupId":"recheios","optionId":"coco","quantity":1}]}],
             "fulfillment":"DELIVERY","neighborhoodId":"centro",
             "address":{"street":"Rua das Acácias","number":"s/n","complement":"Fundos","neighborhood":"Vila Nova","reference":"Portão azul"},
             "payment":{"method":"CASH","changeFor":5000},"expectedTotal":4700,"customer":{"name":"$CUSTOMER_NAME","phone":"$CUSTOMER_PHONE"}}
        """

        place(request, expectedStatus = 201)

        assertEquals(jsonMapper.readTree(request), jsonMapper.readTree(backend.requests.single().body))
    }

    @Test
    fun `the answer to a delivery has the choices, and neither the address nor the note`() {
        backend.answer = { it.respond(201, backendDelivery()) }

        val answer = place(order(), expectedStatus = 201)

        ClientContract.assertFollows("TrackedOrder", answer)
        val item = jsonMapper.readTree(answer)["items"][0]
        assertEquals("Grande", item["variantName"].asString())
        assertEquals(listOf("Queijo coalho", "Coco"), item["groups"][0]["options"].values().map { it["name"].asString() })
        assertTrue(item["note"].isNull)
        assertEquals(emptyList<String>(), listOf("Acácias", "Centro", "Sem açúcar", CUSTOMER_NAME, CUSTOMER_PHONE).filter { it in answer })
    }

    @Test
    fun `the answer to an order that the store already cancelled has the reason, and not what the store wrote`() {
        backend.answer = { it.respond(201, backendCancelledOrder()) }

        val answer = place(order(), expectedStatus = 201)

        ClientContract.assertFollows("TrackedOrder", answer)
        val tracked = jsonMapper.readTree(answer)
        assertEquals(listOf("CANCELLED", "OTHER"), listOf("status", "cancellationReason").map { tracked[it].asString() })
        assertEquals(emptyList<String>(), listOf(WRITTEN_REASON, "desistiu", MEMBER_NAME).filter { it in answer })
    }

    @ParameterizedTest
    @ValueSource(strings = ["422 IDEMPOTENCY_KEY_REUSED", "409 REQUEST_IN_PROGRESS"])
    fun `a key that the backend refuses reaches the customer`(refusal: String) {
        val (status, code) = refusal.split(' ')
        val title = if (status == "409") "Conflict" else "Unprocessable Content"
        val problem = """{"status":$status,"title":"$title","code":"$code"}"""
        backend.answer = { it.respond(status.toInt(), problem, "application/problem+json") }

        assertProblem(place(order(), expectedStatus = status.toInt()), problem)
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
