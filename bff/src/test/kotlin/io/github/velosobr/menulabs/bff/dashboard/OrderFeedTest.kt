package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.CUSTOMER_NAME
import io.github.velosobr.menulabs.bff.CUSTOMER_PHONE
import io.github.velosobr.menulabs.bff.MEMBER_NAME
import io.github.velosobr.menulabs.bff.TRACKING_CODE
import io.github.velosobr.menulabs.bff.WRITTEN_REASON
import io.github.velosobr.menulabs.bff.backendCancelledOrder
import io.github.velosobr.menulabs.bff.backendChange
import io.github.velosobr.menulabs.bff.backendDelivery
import io.github.velosobr.menulabs.bff.backendOrder
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.otherSampleStore
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

class OrderFeedTest : BffTest() {

    private val jsonMapper = JsonMapper()

    @Test
    fun `the queue follows the contract`() {
        backend.answer = { it.respond(200, """{"orders":[${backendOrder()}],"cursor":"7"}""") }

        val queue = get("queue", "OrderQueue")

        assertEquals("7", queue["cursor"].asString())
        val order = queue["orders"].values().single()
        assertEquals("https://menulabs.example/forno-da-vila/orders/$TRACKING_CODE", order["trackingUrl"].asString())
        assertEquals("STOREFRONT", order["source"].asString())
        assertEquals(jsonMapper.readTree("""["ACCEPTED","REJECTED"]"""), order["nextStatuses"])
        assertEquals(jsonMapper.readTree("""["CONFIRMED"]"""), order["payment"]["nextStatuses"])
        assertEquals(
            jsonMapper.readTree("""[{"at":"2026-12-30T12:00:00.123Z","actor":null,"orderStatus":"RECEIVED","paymentStatus":null}]"""),
            order["events"],
        )
        assertEquals("/stores/${sampleStore.id}/queue", backend.requests.single().path)
    }

    @Test
    fun `a delivery has the address and everything that was chosen`() {
        backend.answer = { it.respond(200, """{"orders":[${backendDelivery()}],"cursor":"7"}""") }

        val order = get("queue", "OrderQueue")["orders"][0]

        val sent = jsonMapper.readTree(backendDelivery())
        assertEquals(listOf(sent["address"], sent["items"]), listOf(order["address"], order["items"]))
    }

    @Test
    fun `an order that the store registered has no phone`() {
        val manual = backendOrder().replace("\"STOREFRONT\"", "\"MANUAL\"").replace("\"$CUSTOMER_PHONE\"", "null")
        backend.answer = { it.respond(200, """{"orders":[$manual],"cursor":"7"}""") }

        val order = get("queue", "OrderQueue")["orders"][0]

        assertEquals("MANUAL", order["source"].asString())
        assertEquals(jsonMapper.readTree("""{"name":"$CUSTOMER_NAME","phone":null}"""), order["customer"])
    }

    @Test
    fun `a cancelled order has the reason, what the store wrote and who made each change`() {
        backend.answer = { it.respond(200, """{"changes":[${backendChange(8, backendCancelledOrder())}],"hasMore":false}""") }

        val order = get("order-changes?after=7", "OrderChanges")["changes"][0]["order"]

        assertEquals("CANCELLED", order["status"].asString())
        assertEquals(jsonMapper.readTree("""{"reason":"OTHER","text":"$WRITTEN_REASON"}"""), order["cancellation"])
        val expected = """
            [{"at":"2026-12-30T12:00:00.123Z","actor":null,"orderStatus":"RECEIVED","paymentStatus":null},
             {"at":"2026-12-30T12:01:00Z","actor":"$MEMBER_NAME","orderStatus":"ACCEPTED","paymentStatus":null},
             {"at":"2026-12-30T12:02:00Z","actor":"$MEMBER_NAME","orderStatus":null,"paymentStatus":"CONFIRMED"},
             {"at":"2026-12-30T12:03:00Z","actor":null,"orderStatus":"CANCELLED","paymentStatus":null}]
        """
        assertEquals(jsonMapper.readTree(expected), order["events"])
    }

    @Test
    fun `the changes since a cursor follow the contract, in order`() {
        backend.answer = { it.respond(200, """{"changes":[${backendChange(8)},${backendChange(9)}],"hasMore":true}""") }

        val changes = get("order-changes?after=7", "OrderChanges")

        assertEquals(listOf("8", "9"), changes["changes"].values().map { it["cursor"].asString() })
        assertEquals(true, changes["hasMore"].asBoolean())
        assertEquals("/stores/${sampleStore.id}/order-changes" to "after=7", backend.requests.single().run { path to query })
    }

    @Test
    fun `each dashboard asks for its own store`() {
        backend.answer = { it.respond(200, """{"orders":[],"cursor":"0"}""") }

        get("queue", "OrderQueue", storeId = otherSampleStore.id)

        assertEquals("/stores/${otherSampleStore.id}/queue", backend.requests.single().path)
    }

    @Test
    fun `an expired cursor tells the dashboard to load the queue again`() {
        backend.answer = { it.respond(410, """{"status":410,"title":"Gone","code":"CURSOR_EXPIRED"}""", "application/problem+json") }

        assertEquals("CURSOR_EXPIRED", get("order-changes?after=1", "Problem", expectedStatus = 410)["code"].asString())
    }

    @ParameterizedTest
    @ValueSource(strings = ["queue", "order-changes?after=1"])
    fun `an unknown store is not found, and the backend is not called`(path: String) {
        assertEquals("NOT_FOUND", get(path, "Problem", storeId = "unknown", expectedStatus = 404)["code"].asString())
        assertTrue(backend.requests.isEmpty())
    }

    private fun get(path: String, schemaName: String, storeId: String = sampleStore.id, expectedStatus: Int = 200): JsonNode {
        val body = client.get().uri("/api/stores/$storeId/$path").headers { it.setBearerAuth(ACCESS_TOKEN) }.exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java).returnResult().responseBody!!
        ClientContract.assertFollows(schemaName, body)
        return jsonMapper.readTree(body)
    }
}
