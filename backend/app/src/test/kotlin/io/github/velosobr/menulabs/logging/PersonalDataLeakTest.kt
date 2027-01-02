package io.github.velosobr.menulabs.logging

import io.github.velosobr.menulabs.ADMINISTRATOR_EMAIL
import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.accounts.PASSWORD as OWNER_PASSWORD
import io.github.velosobr.menulabs.accounts.StoreMemberRepository
import io.github.velosobr.menulabs.accounts.TestInbox
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.accounts.resetToken
import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.common.order.OrderRules
import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.media.encoded
import io.github.velosobr.menulabs.media.picture
import io.github.velosobr.menulabs.media.withSegment
import io.github.velosobr.menulabs.orders.OrderStreamConsumer
import io.github.velosobr.menulabs.shared.DeliveryPricing
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.Product
import io.micrometer.core.instrument.MeterRegistry
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter
import io.opentelemetry.sdk.trace.SdkTracerProvider
import jakarta.servlet.Filter
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import jakarta.validation.constraints.Size
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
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
import org.springframework.context.annotation.Primary
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.TestPropertySource
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

private const val NAME = "Zulmira Quaresma"
private const val EMAIL = "zulmira@example.com"
private const val PHONE = "(11) 98765-4321"
private const val ORDER_PHONE = "+5511987654321"
private const val STREET = "Travessa das Magnólias"
private const val HOUSE_NUMBER = "4321-fundos"
private const val CPF = "123.456.789-09"
private const val RANDOM_KEY = "11112222-3333-4444-8888-555566667777"
private const val CPF_DIGITS = "12345678909"
private const val TRACKING_CODE = "zulmira-tracking-code"
private const val PASSWORD = "senha-da-zulmira"
private const val TRACE_ID = "0af7651916cd43dd8448eb211c80319c"

@AutoConfigureMetrics
@AutoConfigureTracing
@TestPropertySource(properties = ["management.tracing.sampling.probability=1.0"])
@Import(LeakTestConfiguration::class, LeakTestController::class)
@ExtendWith(OutputCaptureExtension::class)
class PersonalDataLeakTest : BackendTest() {

    @Autowired
    private lateinit var spans: InMemorySpanExporter

    @Autowired
    private lateinit var tracerProvider: SdkTracerProvider

    @Autowired
    private lateinit var meters: MeterRegistry

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    private lateinit var accessToken: String

    @BeforeEach
    fun setUp() {
        accessToken = register("Reader", "reader-${UUID.randomUUID()}@example.com")["accessToken"].asString()
        spans.reset()
    }

    @Test
    fun `accepted request`(output: CapturedOutput) {
        send("accept", body = customer(NAME), expectedStatus = 200)

        assertNothingLeaked(output, expectedLog = "Customer accepted")
    }

    @Test
    fun `request with an invalid field`(output: CapturedOutput) {
        send("accept", body = customer("$NAME $NAME"), expectedStatus = 400)

        assertNothingLeaked(output)
    }

    @Test
    fun `request with an unreadable body`(output: CapturedOutput) {
        send("accept", body = """{"name": $NAME""", expectedStatus = 400)

        assertNothingLeaked(output)
    }

    @Test
    fun `request to an unknown route`(output: CapturedOutput) {
        send("unknown", body = customer(NAME), expectedStatus = 404)

        assertNothingLeaked(output)
    }

    @Test
    fun `exception with recognizable data in the message`(output: CapturedOutput) {
        send("fail", body = customer(NAME), expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "Unexpected failure")
        assertTrue(output.all.contains("cannot notify [email], [phone], [cpf]")) { output.all }
    }

    @Test
    fun `value refused by the database`(output: CapturedOutput) {
        send("duplicate", body = customer(NAME), expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "accounts_name_key")
    }

    @Test
    fun `row refused by the isolation between stores`(output: CapturedOutput) {
        send("other-store", body = customer(NAME), expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "violates row-level security policy")
    }

    @Test
    fun `exception outside the controllers`(output: CapturedOutput) {
        send("filter", body = customer(NAME), expectedStatus = 500)

        assertNothingLeaked(output, expectedLog = "cannot notify [email]")
    }

    @Test
    fun `order of a customer`(output: CapturedOutput) {
        post("/stores/${UUID.randomUUID()}/orders", body = order(NAME), expectedStatus = 201)

        assertNothingLeaked(output)
    }

    @Test
    fun `order followed by its code`(output: CapturedOutput) {
        val order = JsonMapper.shared().readTree(post("/stores/${UUID.randomUUID()}/orders", body = order(NAME), expectedStatus = 201))
        val code = order["trackingCode"].asString()

        client.get().uri("/storefront/orders/$code?customer={name}", NAME).exchange().expectStatus().isOk
        client.get().uri("/storefront/orders/$code-$TRACKING_CODE").exchange().expectStatus().isNotFound

        assertNothingLeaked(output)
        tracerProvider.forceFlush()
        assertTrue(code !in output.all && code !in spans.finishedSpanItems.toString()) { "The code leaked" }
    }

    @Test
    fun `order read from the queue and from the stream`(output: CapturedOutput) {
        val ownerId = UserId(UUID.fromString(accountOf(accessToken)["id"].asString()))
        val store = UUID.randomUUID()
        post("/stores/$store/orders", body = order(NAME), expectedStatus = 201)

        storeMemberRepository.insertOwner(ownerId, StoreId(store))
        post("/stores/$store/manual-orders", body = order(NAME), expectedStatus = 201)
        client.get().uri("/stores/$store/queue").headers { it.setBearerAuth(accessToken) }.exchange().expectStatus().isOk
        OrderStreamConsumer(baseUrl, store, lastEventId = "0", accessToken).use { consumer ->
            assertTrue(consumer.nextChange().data.contains(NAME))
        }

        assertNothingLeaked(output)
    }

    @Test
    fun `order rejected with a written reason that has personal data`(output: CapturedOutput) {
        val store = UUID.randomUUID()
        storeMemberRepository.insertOwner(UserId(UUID.fromString(accountOf(accessToken)["id"].asString())), StoreId(store))
        val order = JsonMapper.shared().readTree(post("/stores/$store/orders", body = order(NAME), expectedStatus = 201))
        val path = "/stores/$store/orders/${order["id"].asString()}"
        val text = "$NAME $ORDER_PHONE"

        put("$path/status", """{"status":"REJECTED","reason":"OTHER","reasonText":"$text"}""", expectedStatus = 200)
        put("$path/status", """{"status":"CANCELLED","reason":"OTHER","reasonText":"$text"}""", expectedStatus = 409)
        put("$path/status", """{"status":"REJECTED","reason":"OTHER","reasonText":"${"$text ".repeat(10)}"}""", expectedStatus = 400)
        put("$path/status", """{"status":"REJECTED","reason":"$NAME"}""", expectedStatus = 400)
        client.get().uri("$path?customer={name}", NAME).headers { it.setBearerAuth(accessToken) }.exchange().expectStatus().isOk

        assertNothingLeaked(output)
    }

    @Test
    fun `image accepted, refused and read`(output: CapturedOutput) {
        val store = UUID.randomUUID()
        storeMemberRepository.insertOwner(UserId(UUID.fromString(accountOf(accessToken)["id"].asString())), StoreId(store))
        val photo = picture(400, 300).encoded("jpeg").withSegment(marker = 0xE1, NAME.toByteArray())

        val image = JsonMapper.shared().readTree(upload(store, photo, expectedStatus = 201))
        upload(store, "<html>$NAME</html>".toByteArray(), expectedStatus = 422)
        client.get().uri("/images/${image["id"].asString()}/320.webp?customer={name}", NAME).exchange().expectStatus().isOk

        assertNothingLeaked(output)
    }

    @Test
    fun `store of a person, with the phone of the person`(output: CapturedOutput) {
        val slug = "store-${UUID.randomUUID()}".take(40)
        val store = JsonMapper.shared().readTree(post("/stores", """{"name":"$NAME","slug":"$slug"}""", expectedStatus = 201))
        post("/stores", """{"name":"$NAME","slug":"$slug"}""", expectedStatus = 409)

        listOf("" to 200, "" to 409, "-changed" to 400).forEach { (phoneSuffix, status) ->
            client.put().uri("/stores/${store["id"].asString()}/profile").headers { it.setBearerAuth(accessToken) }
                .contentType(MediaType.APPLICATION_JSON)
                .body("""{"version":1,"name":"$NAME","slug":"$slug","whatsappPhone":"$ORDER_PHONE$phoneSuffix"}""")
                .exchange().expectStatus().isEqualTo(status)
        }

        assertNothingLeaked(output)
    }

    @Test
    fun `address of the store, which may be the home of the owner`(output: CapturedOutput) {
        val slug = "store-${UUID.randomUUID()}".take(40)
        val store = JsonMapper.shared().readTree(post("/stores", """{"name":"Store","slug":"$slug"}""", expectedStatus = 201))

        listOf(1 to 200, 1 to 409, 0 to 400, null to 400).forEach { (version, status) ->
            val address = """{"street":"$STREET","number":"$HOUSE_NUMBER","neighborhood":"$NAME","city":"$NAME","state":"SP"}"""
            val area = """{"id":"area","name":"$NAME","fee":400}"""
            client.put().uri("/stores/${store["id"].asString()}/fulfillment").headers { it.setBearerAuth(accessToken) }
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                    """
                    {"version":$version,"fulfillment":{"delivery":{"mode":"BY_NEIGHBORHOOD","areas":[$area]},"pickupEnabled":true,"minimumOrder":0,
                     "address":$address}}
                    """,
                )
                .exchange().expectStatus().isEqualTo(status)
        }
        client.get().uri("/storefront/stores/$slug").exchange().expectStatus().isOk

        assertNothingLeaked(output)
    }

    @Test
    fun `Pix account of the store, which may be the CPF of the owner`(output: CapturedOutput) {
        val session = register("Reader", "pix-${UUID.randomUUID()}@example.com")
        accessToken = session["accessToken"].asString()
        val slug = "store-${UUID.randomUUID()}".take(40)
        val store = JsonMapper.shared().readTree(post("/stores", """{"name":"Store","slug":"$slug"}""", expectedStatus = 201))
        val path = "/stores/${store["id"].asString()}"
        fun payment(version: Int, key: String) =
            """{"version":$version,"payment":{"methods":["PIX"],"pix":{"key":"$key","receiverName":"$NAME","receiverCity":"Magnólias"}}}"""

        put("$path/payment", payment(1, CPF), expectedStatus = 200)
        put("$path/payment", payment(1, CPF), expectedStatus = 409)
        put("$path/payment", payment(2, "$NAME $ORDER_PHONE"), expectedStatus = 400)
        put("$path/payment", """{"version":2,"payment":{"methods":["PIX"],"pix":{"key":$CPF""", expectedStatus = 400)

        val fresh = accessToken
        jdbcTemplate.update(
            "UPDATE accounts.sessions SET authenticated_at = now() - interval '6 minutes' WHERE user_id = ?",
            accountIdOf(fresh),
        )
        val refresh = """{"refreshToken":"${session["refreshToken"].asString()}"}"""
        accessToken = JsonMapper.shared().readTree(post("/auth/refresh", refresh, expectedStatus = 200))["accessToken"].asString()
        put("$path/payment", payment(2, ORDER_PHONE), expectedStatus = 403)
        accessToken = fresh

        listOf(ORDER_PHONE, RANDOM_KEY, EMAIL).forEachIndexed { index, key -> put("$path/payment", payment(2 + index, key), expectedStatus = 200) }
        listOf(path, "$path/pix-changes", "/storefront/stores/$slug").forEach {
            client.get().uri("$it?customer={name}", NAME).headers { headers -> headers.setBearerAuth(accessToken) }.exchange().expectStatus().isOk
        }

        assertNothingLeaked(output)
    }

    @Test
    fun `product with the name and the phone of a person`(output: CapturedOutput) {
        val store = JsonMapper.shared().readTree(post("/stores", """{"name":"Store","slug":"${"store-${UUID.randomUUID()}".take(40)}"}""", expectedStatus = 201))
        val path = "/stores/${store["id"].asString()}"
        val category = JsonMapper.shared().readTree(post("$path/categories", """{"name":"$NAME"}""", expectedStatus = 201))

        listOf("1000" to 201, "-1" to 400, "null" to 400, NAME to 400).forEach { (price, status) ->
            val product = """{"name":"$NAME","description":"$ORDER_PHONE","price":$price,"variants":[],"groups":[]}"""
            post("$path/products", """{"categoryId":${category["id"]},"product":$product}""", status)
        }

        assertNothingLeaked(output)
    }

    @Test
    fun `order refused by a rule or by an invalid field`(output: CapturedOutput) {
        post("/stores/${UUID.randomUUID()}/orders", body = order(NAME, expectedTotal = 1), expectedStatus = 422)
        post("/stores/${UUID.randomUUID()}/orders", body = order(NAME, houseNumber = HOUSE_NUMBER.repeat(3)), expectedStatus = 400)
        post("/stores/${UUID.randomUUID()}/orders", body = order(NAME).replace("DELIVERY", NAME), expectedStatus = 400)

        assertNothingLeaked(output)
    }

    @Test
    fun `account from the registration to a refused password`(output: CapturedOutput) {
        val session = register(NAME, EMAIL)
        accessToken = session["accessToken"].asString()

        client.get().uri("/account").headers { it.setBearerAuth(accessToken) }.exchange().expectStatus().isOk
        client.get().uri("/account").headers { it.setBearerAuth("$accessToken-changed") }.exchange().expectStatus().isUnauthorized
        post("/auth/registrations", registration(NAME, EMAIL), expectedStatus = 409)
        post("/auth/registrations", registration("", EMAIL), expectedStatus = 400)
        post("/auth/registrations", registration(NAME, EMAIL, password = EMAIL), expectedStatus = 400)
        post("/auth/sessions", """{"email":"$EMAIL","password":"$PASSWORD"}""", expectedStatus = 200)
        post("/auth/sessions", """{"email":"$EMAIL","password":"$PASSWORD-wrong"}""", expectedStatus = 422)

        assertNothingLeaked(output)
    }

    @Test
    fun `session from the renewal to the end`(output: CapturedOutput) {
        val session = register(NAME, "session-$EMAIL")
        accessToken = session["accessToken"].asString()
        val refresh = """{"refreshToken":"${session["refreshToken"].asString()}"}"""

        val second = JsonMapper.shared().readTree(post("/auth/refresh", refresh, expectedStatus = 200))["refreshToken"].asString()
        post("/auth/reauthentication", """{"password":"$PASSWORD"}""", expectedStatus = 200)
        post("/auth/reauthentication", """{"password":"$PASSWORD-wrong"}""", expectedStatus = 422)
        post("/auth/refresh", """{"refreshToken":"$second"}""", expectedStatus = 200)
        post("/auth/refresh", refresh, expectedStatus = 401)
        post("/auth/sign-out", refresh, expectedStatus = 204)

        assertNothingLeaked(output, expectedLog = "An old refresh token was used again")
    }

    @Test
    fun `password reset, with an e-mail that is sent, one that fails and a link used twice`(output: CapturedOutput) {
        val email = "reset-$EMAIL"
        register(NAME, email)

        post("/auth/password-reset-requests", """{"email":"$email"}""", expectedStatus = 202)
        val token = inbox.awaitEmails(email).single().resetToken
        inbox.failFor(email, times = 3)
        post("/auth/password-reset-requests", """{"email":"$email"}""", expectedStatus = 202)
        await().until { output.all.contains("The e-mail of a password reset was not sent") }
        post("/auth/password-reset-requests", """{"email":"$EMAIL $NAME"}""", expectedStatus = 400)

        post("/auth/password-resets", """{"token":"$token","newPassword":"$email"}""", expectedStatus = 400)
        post("/auth/password-resets", """{"token":"$token","newPassword":"$PASSWORD-nova"}""", expectedStatus = 204)
        post("/auth/password-resets", """{"token":"$token","newPassword":"$PASSWORD-nova"}""", expectedStatus = 422)

        assertNothingLeaked(output, expectedLog = "550 <[email]> refused")
        assertTrue(output.all.contains("/reset-password#token=[token]")) { output.all }
    }

    @Test
    fun `help of an administrator to a person`(output: CapturedOutput) {
        val email = "help-$EMAIL"
        val slug = "store-${UUID.randomUUID()}".take(40)
        accessToken = register(NAME, email)["accessToken"].asString()
        post("/stores", """{"name":"$NAME","slug":"$slug"}""", expectedStatus = 201)
        registerAdministrator()
        accessToken = JsonMapper.shared().readTree(
            post("/auth/sessions", """{"email":"$ADMINISTRATOR_EMAIL","password":"$OWNER_PASSWORD"}""", expectedStatus = 200),
        )["accessToken"].asString()

        post("/admin/recovery-links", """{"email":"$email"}""", expectedStatus = 202)
        inbox.awaitEmails(email)
        post("/admin/recovery-links", """{"email":"unknown-$email"}""", expectedStatus = 404)
        post("/admin/recovery-links", """{"email":"$email $NAME"}""", expectedStatus = 400)
        post("/admin/email-changes", """{"email":"$email","newEmail":"new-$email"}""", expectedStatus = 202)
        post("/admin/email-changes", """{"email":"$email","newEmail":"$email"}""", expectedStatus = 409)
        post("/admin/email-changes", """{"email":"$email","newEmail":"$NAME"}""", expectedStatus = 400)
        post("/admin/email-changes/finish", """{"email":"$email"}""", expectedStatus = 409)
        inbox.awaitEmails(email, count = 2)
        post("/admin/stores/$slug/block", """{"reason":"$NAME"}""", expectedStatus = 400)
        inbox.failFor(email, times = 3)
        post("/admin/stores/$slug/block", """{"reason":"FRAUD"}""", expectedStatus = 204)
        await().until { output.all.contains("An e-mail was not sent") }

        assertNothingLeaked(output, expectedLog = "Administrative operation recorded: Operation(administratorId=$ADMINISTRATOR_ID, type=RECOVERY_LINK")
    }

    @Test
    fun `logs carry the received trace`(output: CapturedOutput) {
        send("fail", body = customer(NAME), expectedStatus = 500)

        assertTrue(output.all.lines().single { it.contains("Unexpected failure") }.contains(TRACE_ID)) { output.all }
        assertEquals(listOf(TRACE_ID), spans.finishedSpanItems.filter { it.name.endsWith("/leak-test/{code}/fail") }.map { it.traceId })
    }

    private fun customer(name: String) = """{"name":"$name","email":"$EMAIL","phone":"$PHONE","cpf":"$CPF"}"""

    private fun order(name: String, expectedTotal: Long = 2200, houseNumber: String = HOUSE_NUMBER) = """
        {"items":[{"productId":"x-salada","quantity":1,"note":"para $NAME"}],"fulfillment":"DELIVERY","payment":{"method":"CARD"},
         "address":{"street":"$STREET","number":"$houseNumber","complement":"$NAME","neighborhood":"$NAME","reference":"$ORDER_PHONE"},
         "expectedTotal":$expectedTotal,"customer":{"name":"$name","phone":"$ORDER_PHONE"}}
    """

    private fun registration(name: String, email: String, password: String = PASSWORD) =
        """{"name":"$name","email":"$email","password":"$password"}"""

    private fun register(name: String, email: String): JsonNode = JsonMapper.shared().readTree(
        client.post().uri("/auth/registrations")
            .contentType(MediaType.APPLICATION_JSON)
            .body(registration(name, email))
            .exchange()
            .expectStatus().isCreated
            .expectBody(String::class.java)
            .returnResult()
            .responseBody,
    )

    private fun accountOf(accessToken: String): JsonNode = JsonMapper.shared().readTree(
        client.get().uri("/account").headers { it.setBearerAuth(accessToken) }.exchange()
            .expectBody(String::class.java).returnResult().responseBody,
    )

    private fun send(action: String, body: String, expectedStatus: Int) =
        post("/leak-test/$TRACKING_CODE/$action", body, expectedStatus)

    private fun upload(store: UUID, content: ByteArray, expectedStatus: Int): String {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(content) {
            override fun getFilename() = "$NAME $PHONE.jpg"
        })
        return post("/stores/$store/images", form, expectedStatus, MediaType.MULTIPART_FORM_DATA).orEmpty()
    }

    private fun put(path: String, body: String, expectedStatus: Int) {
        client.put().uri("$path?customer={name}", NAME)
            .headers { it.setBearerAuth(accessToken) }
            .header("X-Customer", NAME)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus().isEqualTo(expectedStatus)
    }

    private fun post(path: String, body: Any, expectedStatus: Int, type: MediaType = MediaType.APPLICATION_JSON): String? {
        val answer = client.post().uri("$path?customer={name}", NAME)
            .headers { it.setBearerAuth(accessToken) }
            .header("X-Customer", NAME)
            .header("Idempotency-Key", "${UUID.randomUUID()}")
            .header("traceparent", "00-$TRACE_ID-b7ad6b7169203331-01")
            .contentType(type)
            .body(body)
            .exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody(String::class.java)
            .returnResult()
            .responseBody
        await().until {
            tracerProvider.forceFlush()
            spans.finishedSpanItems.any { it.kind == SpanKind.SERVER && it.traceId == TRACE_ID }
        }
        return answer
    }

    private fun assertNothingLeaked(output: CapturedOutput, expectedLog: String = "") {
        val tags = meters.meters.flatMap { it.id.tags }.joinToString()
        assertTrue(output.all.contains(expectedLog)) { "Expected \"$expectedLog\" in:\n${output.all}" }
        assertTrue(meters.find("http.server.requests").meters().isNotEmpty()) { "No request metric was recorded" }

        val sources = mapOf("log" to output.all, "spans" to spans.finishedSpanItems.toString(), "metrics" to tags)
        val leaks = sources.flatMap { (source, content) ->
            listOf(NAME, "Zulmira", "zulmira", "Quaresma", EMAIL, PHONE, ORDER_PHONE, STREET, "Magnólias", HOUSE_NUMBER, CPF, CPF_DIGITS, RANDOM_KEY, TRACKING_CODE, PASSWORD, "eyJ", "mlr_", "mlp_").filter(content::contains).map { "$it in $source" }
        }
        assertEquals(emptyList<String>(), leaks) { sources.toString() }
    }
}

@TestConfiguration(proxyBeanMethods = false)
class LeakTestConfiguration {

    @Bean
    fun spanExporter(): InMemorySpanExporter = InMemorySpanExporter.create()

    @Bean
    @Primary
    fun leakTestMenus() = StoreMenus { _, _ -> listOf(Product("x-salada", "X-salada", available = true, price = Money(2200), groups = emptyList())) }

    @Bean
    @Primary
    fun leakTestOrderRules() = StoreOrderRules { _, _ ->
        OrderRules(currency = "BRL", OrderSettings(DeliveryPricing.Fixed(Money.ZERO), pickupEnabled = true, Money.ZERO, setOf(PaymentMethod.CARD)), StoreAvailability())
    }

    @Bean
    fun failingFilter() = Filter { request, response, chain ->
        if ((request as HttpServletRequest).requestURI.endsWith("/filter")) error("cannot notify $EMAIL")
        chain.doFilter(request, response)
    }
}

data class LeakTestCustomer(@field:Size(max = 20) val name: String, val email: String, val phone: String, val cpf: String)

@TestComponent
@RestController
class LeakTestController(private val jdbcTemplate: JdbcTemplate, private val storeTransactions: StoreTransactions) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @PostMapping("/leak-test/{code}/accept")
    fun accept(
        @PathVariable code: String,
        @RequestParam customer: String,
        @RequestHeader("X-Customer") header: String,
        @Valid @RequestBody body: LeakTestCustomer,
    ): LeakTestCustomer {
        MDC.putCloseable("contact", body.email).use {
            logger.atInfo().addKeyValue("phone", body.phone).log("Customer accepted: {}", body.cpf)
        }
        return body
    }

    @PostMapping("/leak-test/{code}/fail")
    fun fail(@RequestBody body: LeakTestCustomer): Nothing =
        error("cannot notify ${body.email}, ${body.phone}, ${body.cpf}")

    @PostMapping("/leak-test/{code}/duplicate")
    fun duplicate(@RequestBody body: LeakTestCustomer) {
        repeat(2) { jdbcTemplate.update("INSERT INTO sample.accounts (name) VALUES (?)", body.name) }
    }

    @PostMapping("/leak-test/{code}/other-store")
    fun writeToOtherStore(@RequestBody body: LeakTestCustomer) {
        storeTransactions.inStore(StoreId(UUID.randomUUID())) {
            jdbcTemplate.update("INSERT INTO sample.orders (store_id, id, customer) VALUES (gen_random_uuid(), gen_random_uuid(), ?)", body.name)
        }
    }
}
