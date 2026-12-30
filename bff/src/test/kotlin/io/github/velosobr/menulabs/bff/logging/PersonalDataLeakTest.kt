package io.github.velosobr.menulabs.bff.logging

import com.sun.net.httpserver.HttpExchange
import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.StubOrderFeed
import io.github.velosobr.menulabs.bff.backendChange
import io.github.velosobr.menulabs.bff.backendOrder
import io.github.velosobr.menulabs.bff.dashboard.OrderStreamConsumer
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.storefront.page.FailingPageController
import io.micrometer.core.instrument.MeterRegistry
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter
import io.opentelemetry.sdk.trace.SdkTracerProvider
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing
import org.springframework.boot.test.context.TestComponent
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.service.annotation.PostExchange
import org.springframework.web.service.registry.ImportHttpServices
import java.util.UUID

private const val NAME = "Zulmira Quaresma"
private const val EMAIL = "zulmira@example.com"
private const val PHONE = "(11) 98765-4321"
private const val CPF = "123.456.789-09"
private const val TRACKING_CODE = "zulmira-tracking-code"
private const val CLIENT_TRACE_ID = "0af7651916cd43dd8448eb211c80319c"
private const val CUSTOMER = """{"name":"$NAME","email":"$EMAIL","phone":"$PHONE","cpf":"$CPF"}"""

@AutoConfigureMetrics
@AutoConfigureTracing
@TestPropertySource(properties = ["management.tracing.sampling.probability=1.0"])
@Import(LeakTestConfiguration::class, LeakTestController::class, FailingPageController::class)
@ExtendWith(OutputCaptureExtension::class)
class PersonalDataLeakTest : BffTest() {

    @Autowired
    private lateinit var spans: InMemorySpanExporter

    @Autowired
    private lateinit var tracerProvider: SdkTracerProvider

    @Autowired
    private lateinit var meters: MeterRegistry

    @BeforeEach
    fun setUp() {
        spans.reset()
    }

    @Test
    fun `accepted request`(output: CapturedOutput) {
        backend.answer = { it.respond(200, CUSTOMER) }

        send(expectedStatus = 200)

        assertNothingLeaked(output, expectedLog = "Customer accepted")
    }

    @Test
    fun `order of the storefront`(output: CapturedOutput) {
        backend.answer = { it.respond(201, backendOrder(customerName = NAME, customerPhone = PHONE)) }

        client.post().uri("/api/storefront/stores/forno-da-vila/orders")
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                """{"items":[],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":0,
                "customer":{"name":"$NAME","phone":"$PHONE"},"address":{"street":"$NAME","number":"1"}}""",
            )
            .exchange()
            .expectStatus().isCreated()
        awaitSpan("http post /")

        assertTrue(backend.requests.single().body.contains(NAME))
        assertNothingLeaked(output)
    }

    @Test
    fun `page of the store`(output: CapturedOutput) {
        client.get().uri("/${sampleStore.profile.slug}?customer={name}&phone={phone}", NAME, PHONE).exchange().expectStatus().isOk()
        awaitSpan("http get /{slug}")

        assertNothingLeaked(output)
    }

    @Test
    fun `page of the checkout`(output: CapturedOutput) {
        client.get().uri("/${sampleStore.profile.slug}/checkout?name={name}&phone={phone}", NAME, PHONE).exchange().expectStatus().isOk()
        awaitSpan("http get /{slug}/checkout")

        assertNothingLeaked(output)
    }

    @Test
    fun `page of the product`(output: CapturedOutput) {
        client.get().uri("/roxo-gelado/products/acai-no-copo?name={name}&phone={phone}", NAME, PHONE).exchange().expectStatus().isOk()
        awaitSpan("http get /{slug}/products/{productId}")

        assertNothingLeaked(output)
    }

    @Test
    fun `page that fails because of the backend`(output: CapturedOutput) {
        backend.answer = { it.respond(500, CUSTOMER) }

        client.get().uri("/failing-pages/backend?customer={name}", NAME).exchange().expectStatus().isEqualTo(500)
        awaitSpan("http get /failing-pages")

        assertNothingLeaked(output, expectedLog = "Backend call failed")
    }

    @Test
    fun `queue of the dashboard`(output: CapturedOutput) {
        backend.answer = { it.respond(200, """{"orders":[${backendOrder(customerName = NAME, customerPhone = PHONE)}],"cursor":"1"}""") }

        val queue = client.get().uri("/api/stores/${sampleStore.id}/queue").exchange()
            .expectStatus().isOk()
            .expectBody(String::class.java).returnResult().responseBody
        awaitSpan("http get /")

        assertTrue(checkNotNull(queue).contains(NAME))
        assertNothingLeaked(output)
    }

    @Test
    fun `live channel of the dashboard`(output: CapturedOutput) {
        val feed = StubOrderFeed()
        backend.answer = feed

        OrderStreamConsumer(baseUrl, sampleStore.id, cursor = "0").use { dashboard ->
            feed.placeOrder { backendChange(it, backendOrder(customerName = NAME, customerPhone = PHONE)) }
            assertTrue(dashboard.nextChange().data.contains(NAME))
            feed.placeOrder { """{"cursor":"$it","order":{"number":"$NAME, $PHONE"}}""" }
            assertTrue(dashboard.awaitEnd(timeoutSeconds = 5))
        }
        awaitSpan("http get /")

        assertNothingLeaked(output, expectedLog = "Backend order stream interrupted")
        assertEquals(1, spans.finishedSpanItems.map { it.traceId }.toSet().size) { spans.finishedSpanItems.toString() }
    }

    @Test
    fun `request with an unreadable body`(output: CapturedOutput) {
        send(body = """{"name": $NAME""", expectedStatus = 400)

        assertNothingLeaked(output)
    }

    @Test
    fun `request to an unknown route`(output: CapturedOutput) {
        send(action = "unknown", expectedStatus = 404, expectedSpan = "http post")

        assertNothingLeaked(output)
    }

    @Test
    fun `backend error that repeats the request`(output: CapturedOutput) {
        backend.answer = { it.respond(500, CUSTOMER) }

        send(expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "Backend call failed")
    }

    @Test
    fun `backend error with a value where the contract has a code`(output: CapturedOutput) {
        backend.answer = { it.respond(409, """{"status":409,"title":"Conflict","code":"$NAME"}""") }

        send(expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "Backend call failed")
    }

    @Test
    fun `backend response of the wrong type`(output: CapturedOutput) {
        backend.answer = { it.respond(200, """{"name":{"$NAME":"$EMAIL"}}""") }

        send(expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "Backend call failed")
    }

    @Test
    fun `backend that closes the connection`(output: CapturedOutput) {
        backend.answer = HttpExchange::close

        send(expectedStatus = 503)

        assertNothingLeaked(output, expectedLog = "Backend call failed")
    }

    @Test
    fun `exception with recognizable data in the message`(output: CapturedOutput) {
        send(action = "fail", expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "cannot notify [email], [phone], [cpf]")
    }

    @Test
    fun `logs and the backend share a trace that the client does not choose`(output: CapturedOutput) {
        backend.answer = { it.respond(500) }

        send(expectedStatus = 500)

        val headers = backend.requests.single().headers
        val traceId = headers.getValue("Traceparent").single().split('-')[1]
        assertFalse(traceId == CLIENT_TRACE_ID)
        assertFalse("Baggage" in headers) { headers.toString() }
        assertTrue(output.all.lines().single { it.contains("Backend call failed") }.contains(traceId)) { output.all }
        assertEquals(setOf(traceId), spans.finishedSpanItems.map { it.traceId }.toSet())
    }

    private fun send(action: String = "register", body: String = CUSTOMER, expectedStatus: Int, expectedSpan: String = "http post /") {
        client.post().uri("/leak-test/$TRACKING_CODE/$action?customer={name}", NAME)
            .header("X-Customer", NAME)
            .header("traceparent", "00-$CLIENT_TRACE_ID-b7ad6b7169203331-01")
            .header("baggage", "customer=zulmira")
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus().isEqualTo(expectedStatus)
        awaitSpan(expectedSpan)
    }

    private fun awaitSpan(name: String) = await().until {
        tracerProvider.forceFlush()
        spans.finishedSpanItems.any { it.name.startsWith(name) }
    }

    private fun assertNothingLeaked(output: CapturedOutput, expectedLog: String = "") {
        val tags = meters.meters.flatMap { it.id.tags }.joinToString()
        assertTrue(output.all.contains(expectedLog)) { "Expected \"$expectedLog\" in:\n${output.all}" }
        assertTrue(meters.find("http.server.requests").meters().isNotEmpty()) { "No request metric was recorded" }

        val sources = mapOf("log" to output.all, "spans" to spans.finishedSpanItems.toString(), "metrics" to tags)
        val leaks = sources.flatMap { (source, content) ->
            listOf(NAME, "Zulmira", "Quaresma", EMAIL, PHONE, CPF, TRACKING_CODE).filter(content::contains).map { "$it in $source" }
        }
        assertEquals(emptyList<String>(), leaks) { sources.toString() }
    }
}

data class LeakTestCustomer(val name: String, val email: String, val phone: String, val cpf: String)

interface LeakTestApi {

    @PostExchange("/leak-test/{code}")
    fun register(@PathVariable code: String, @RequestParam customer: String, @RequestBody body: LeakTestCustomer): LeakTestCustomer
}

@TestConfiguration(proxyBeanMethods = false)
@ImportHttpServices(group = "backend", types = [LeakTestApi::class])
class LeakTestConfiguration {

    @Bean
    fun spanExporter(): InMemorySpanExporter = InMemorySpanExporter.create()
}

@TestComponent
@RestController
class LeakTestController(private val leakTestApi: LeakTestApi) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @PostMapping("/leak-test/{code}/register")
    fun register(
        @PathVariable code: String,
        @RequestParam customer: String,
        @RequestHeader("X-Customer") header: String,
        @RequestBody body: LeakTestCustomer,
    ): LeakTestCustomer {
        val registered = leakTestApi.register(code, customer, body)
        MDC.putCloseable("contact", registered.email).use {
            logger.atInfo().addKeyValue("phone", registered.phone).log("Customer accepted: {}", registered.cpf)
        }
        return registered
    }

    @PostMapping("/leak-test/{code}/fail")
    fun fail(@RequestBody body: LeakTestCustomer): Nothing =
        error("cannot notify ${body.email}, ${body.phone}, ${body.cpf}")
}
