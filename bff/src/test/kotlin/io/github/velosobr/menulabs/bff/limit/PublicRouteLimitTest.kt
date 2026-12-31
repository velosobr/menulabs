package io.github.velosobr.menulabs.bff.limit

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.backendOrder
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.otherSampleStore
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.TestComponent
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.time.Duration
import java.util.UUID

@Import(SampleOrderStatusController::class)
class PublicRouteLimitTest : BffTest() {

    private val slug = sampleStore.profile.slug

    @Test
    fun `a network that floods a store with orders waits, and the other store and network do not`() {
        backend.answer = { it.respond(201, backendOrder()) }

        repeat(30) { placeOrder().expectStatus().isCreated() }
        val refused = placeOrder().expectStatus().isEqualTo(429)

        ClientContract.assertFollows("Problem", refused.expectBody(String::class.java).returnResult().responseBody!!)
        refused.expectHeader().valueEquals(HttpHeaders.RETRY_AFTER, "15")
        assertEquals(30, backend.requests.size)
        placeOrder(otherSampleStore.profile.slug).expectStatus().isCreated()
        placeOrder(from = clientFrom(newNetwork())).expectStatus().isCreated()
    }

    @Test
    fun `another way to write the address of the store does not start again`() {
        backend.answer = { it.respond(201, backendOrder()) }
        repeat(30) { placeOrder() }

        listOf("%66${slug.drop(1)}", "$slug;a=1").forEach { placeOrder(it).expectStatus().isEqualTo(429) }
    }

    @Test
    fun `the status of an order has a wide limit`() {
        val start = System.nanoTime()
        val accepted = generateSequence(0) { it + 1 }
            .takeWhile { client.get().uri("/api/storefront/orders/$it").exchange().returnResult(String::class.java).status.value() == 200 }
            .take(5000)
            .count()
        val returned = Duration.ofNanos(System.nanoTime() - start).toMillis() / 100

        assertTrue(accepted in 600..600 + returned + 1) { "$accepted, with $returned returned" }
    }

    private fun placeOrder(slug: String = this.slug, from: RestTestClient = client): RestTestClient.ResponseSpec =
        from.post().uri(URI("$baseUrl/api/storefront/stores/$slug/orders"))
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"items":[],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":0,"customer":{"name":"A","phone":"B"}}""")
            .exchange()
}

// TODO(bff-storefront): remove when the route exists.
@TestComponent
@RestController
class SampleOrderStatusController {

    @GetMapping("/api/storefront/orders/{trackingCode}")
    fun getStatus(@PathVariable trackingCode: String) = trackingCode
}
