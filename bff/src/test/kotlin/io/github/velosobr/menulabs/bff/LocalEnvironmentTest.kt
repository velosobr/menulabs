package io.github.velosobr.menulabs.bff

import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.dashboard.OrderStreamConsumer
import io.github.velosobr.menulabs.bff.dashboard.ReceivedChange
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.TemporaryStoresConfig
import io.github.velosobr.menulabs.bff.storefront.page.TemporaryMenuConfig
import org.awaitility.Awaitility.await
import org.jsoup.Jsoup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.net.URI
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.imageio.ImageIO

private val maxArrival = Duration.ofSeconds(5)

@Tag("local-environment")
class LocalEnvironmentTest {

    private val url = System.getenv("MENULABS_BFF_URL") ?: "http://127.0.0.1:8081"
    private val backendUrl = System.getenv("MENULABS_BACKEND_URL") ?: "http://127.0.0.1:8080"
    private val dashboardUrl = System.getenv("MENULABS_DASHBOARD_URL") ?: "http://localhost:5173"
    private val mailboxUrl = System.getenv("MENULABS_MAILBOX_URL") ?: "http://127.0.0.1:8025"
    private val client = RestTestClient.bindToServer().baseUrl(url).build()
    private val jsonMapper = JsonMapper()
    private val store = sampleStore("brasa-27")
    private val otherStore = sampleStore("massa-da-praca")
    private val session by lazy { signInAsOwner() }
    private val accessToken get() = session["accessToken"].asString()

    @Test
    fun `an order reaches every open dashboard of the store in time`() {
        val start = queueCursor(store)
        follow(store, start).use { first ->
            follow(store, start).use { second ->
                repeat(5) {
                    val sentAt = Instant.now()
                    val number = placeOrder(store)
                    listOf(first, second).forEachIndexed { index, dashboard ->
                        val change = dashboard.nextChange()
                        val delay = Duration.between(sentAt, change.at)

                        println("order $number  sent $sentAt  arrived at dashboard ${index + 1} ${change.at}  ${delay.toMillis()} ms")
                        assertEquals(number, numberOf(change))
                        assertTrue(delay <= maxArrival) { "Took $delay" }
                    }
                }
            }
        }
    }

    @Test
    fun `a dashboard that comes back receives what it missed, and only from its store`() {
        val last = follow(store, queueCursor(store)).use { dashboard ->
            placeOrder(store)
            dashboard.nextChange().cursor
        }
        val missed = placeOrder(store)
        placeOrder(otherStore)
        val alsoMissed = placeOrder(store)

        follow(store, last).use { dashboard ->
            val changes = List(2) { dashboard.nextChange() }

            assertEquals(listOf(missed, alsoMissed), changes.map(::numberOf))
            val recovered = get(store, "order-changes?after=$last", "OrderChanges")["changes"].values()
            assertEquals(changes.map { jsonMapper.readTree(it.data) }, recovered.toList())
        }
    }

    @Test
    fun `a request that is repeated returns the same order, and the dashboard receives one`() {
        val cursor = queueCursor(store)
        val key = UUID.randomUUID().toString()

        val answers = List(3) { sendOrder(store, key).checked("TrackedOrder", expectedStatus = 201) }

        assertEquals(1, answers.toSet().size)
        assertEquals(1, get(store, "order-changes?after=$cursor", "OrderChanges")["changes"].values().count { it["order"]["trackingUrl"] == answers.first()["trackingUrl"] })
        val reused = sendOrder(store, key, name = "Rafael Torres").checked("Problem", expectedStatus = 422)
        assertEquals("IDEMPOTENCY_KEY_REUSED", reused["code"].asString())
    }

    @Test
    fun `a cursor that the backend does not know is refused`() {
        listOf("order-changes", "order-changes/stream").forEach { path ->
            val problem = get(store, "$path?after=999999999", "Problem", expectedStatus = 410)

            assertEquals("CURSOR_EXPIRED", problem["code"].asString())
        }
    }

    @Test
    fun `the page of a store opens with its files`() {
        val html = client.get().uri("/${store.profile.slug}").exchange()
            .expectStatus().isOk()
            .expectBody(String::class.java).returnResult().responseBody
        val page = Jsoup.parse(checkNotNull(html))
        val files = page.select("link").eachAttr("href") + page.select("script").eachAttr("src")

        assertEquals(store.profile.name, page.select("h1").text())
        assertTrue(files.size >= 4)
        files.forEach { client.get().uri(it).exchange().expectStatus().isOk() }
    }

    @Test
    fun `the backend has the same sample stores`() {
        listOf(store, otherStore).forEach { expected ->
            val body = RestTestClient.bindToServer().baseUrl(backendUrl).build().get().uri("/storefront/stores/${expected.profile.slug}").exchange()
                .expectStatus().isOk()
                .expectBody(String::class.java).returnResult().responseBody
            val found = jsonMapper.readTree(body)
            val profile = found["profile"]

            ClientContract.assertFollows("PublicStore", profile.toString())
            assertEquals(expected.id, found["id"].asString())
            assertEquals(
                with(expected.profile) { listOf(name, slug, brandColor, currency, timeZone) },
                listOf("name", "slug", "brandColor", "currency", "timeZone").map { profile[it].stringValue(null) },
            )
            ClientContract.assertFollows("StoreAvailability", found["availability"].toString())
            ClientContract.assertFollows("FulfillmentSettings", found["fulfillment"].toString())
            assertEquals(jsonMapper.valueToTree<JsonNode>(expected.address), found["fulfillment"]["address"])
            assertTrue(found["availability"]["open"].asBoolean())
        }
    }

    @Test
    fun `the backend sells the products that the pages show`() {
        listOf(store, otherStore).forEach { store ->
            val body = RestTestClient.bindToServer().baseUrl(backendUrl).build().get().uri("/storefront/stores/${store.id}/menu").exchange()
                .expectStatus().isOk()
                .expectBody(String::class.java).returnResult().responseBody
            val sold = jsonMapper.readTree(body)["categories"].values().flatMap { category ->
                category["products"].values().filter { it["available"].asBoolean() }.map { product ->
                    listOf(category["name"], product["id"], product["name"], product["description"]).map { it.asString() } + product["price"].asLong()
                }
            }

            val shown = TemporaryMenuConfig().sampleMenus().menuOf(store).sections.flatMap { section ->
                section.products.map { listOf(section.name, it.id, it.name, it.description, it.product.price?.minorUnits) }
            }
            assertEquals(shown, sold)
        }
    }

    @Test
    fun `a photo sent to the backend opens at the address of the storefront`() {
        val photo = ByteArrayOutputStream().also { ImageIO.write(BufferedImage(1600, 1200, BufferedImage.TYPE_INT_RGB), "jpeg", it) }.toByteArray()

        val accepted = upload(photo).checked("Image", expectedStatus = 201)
        val refused = upload("<html></html>".toByteArray()).checked("Problem", expectedStatus = 422)

        assertEquals("IMAGE_INVALID", refused["code"].asString())
        assertEquals(listOf(320, 640, 960, 1280), accepted["sources"].values().map { it["width"].asInt() })
        accepted["sources"].values().forEach { source ->
            val content = client.get().uri(URI(source["url"].asString()).path).exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("image/webp")
                .expectBody(ByteArray::class.java).returnResult().responseBody
            assertEquals("WEBP", String(checkNotNull(content), 8, 4))
        }
    }

    @Test
    fun `the app signs in, renews and signs out with the token in the body`() {
        val renewed = postToSession("refresh", """{"refreshToken":"${session["refreshToken"].asString()}"}""").checked("Session", expectedStatus = 200)
        val refreshToken = renewed["refreshToken"].asString()
        getAccount(renewed["accessToken"].asString()).checked("Account", expectedStatus = 200)

        postToSession("sign-out", """{"refreshToken":"$refreshToken"}""").expectStatus().isNoContent()

        getAccount(renewed["accessToken"].asString()).checked("Problem", expectedStatus = 401)
        postToSession("refresh", """{"refreshToken":"$refreshToken"}""").checked("Problem", expectedStatus = 401)
    }

    @Test
    fun `the browser signs in, renews and signs out with the cookie`() {
        val signedIn = postToSession(
            "sessions",
            """{"email":"dono@example.com","password":"example-password","refreshTokenDelivery":"COOKIE"}""",
            dashboardUrl,
        )
        assertTrue(signedIn.checked("Session", expectedStatus = 200)["refreshToken"].isNull)
        val renewed = postToSession("refresh", "{}", dashboardUrl, signedIn.sessionCookie().substringBefore(';'))
        assertTrue(renewed.checked("Session", expectedStatus = 200)["refreshToken"].isNull)
        val cookie = renewed.sessionCookie().substringBefore(';')

        val signedOut = postToSession("sign-out", "{}", dashboardUrl, cookie)

        signedOut.expectStatus().isNoContent()
        assertTrue("Max-Age=0" in signedOut.sessionCookie())
        val ended = postToSession("refresh", "{}", dashboardUrl, cookie)
        ended.checked("Problem", expectedStatus = 401)
        assertTrue("Max-Age=0" in ended.sessionCookie())
    }

    @Test
    fun `signing out ends the open channel, and the next order does not arrive by it`() {
        follow(store, queueCursor(store)).use { dashboard ->
            placeOrder(store)
            dashboard.nextChange()

            postToSession("sign-out", """{"refreshToken":"${session["refreshToken"].asString()}"}""").expectStatus().isNoContent()
            placeOrder(store)

            assertTrue(dashboard.awaitEnd(timeoutSeconds = 5))
            assertTrue(dashboard.hasNoChange())
        }
    }

    @Test
    fun `another account does not see the store, which looks like one that does not exist`() {
        val person = """{"name":"Rafael Torres","email":"${UUID.randomUUID()}@example.com","password":"nhoque de domingo","refreshTokenDelivery":"BODY"}"""
        val stranger = postToSession("registrations", person).checked("Session", expectedStatus = 201)["accessToken"].asString()

        for (path in listOf("queue", "order-changes?after=0", "order-changes/stream?after=0")) {
            val answers = listOf(store.id, UUID.randomUUID().toString()).map { storeId ->
                client.get().uri("/api/stores/$storeId/$path").headers { it.setBearerAuth(stranger) }.exchange().checked("Problem", expectedStatus = 404)
            }
            assertEquals(answers.first(), answers.last())
        }
        assertTrue(getAccount(stranger).checked("Account", expectedStatus = 200)["stores"].isEmpty)
    }

    @Test
    fun `without a session nobody reads the orders, neither through the BFF nor in the backend`() {
        client.get().uri("/api/stores/${store.id}/queue").exchange().checked("Problem", expectedStatus = 401)
        RestTestClient.bindToServer().baseUrl(backendUrl).build().get().uri("/stores/${store.id}/queue").exchange().expectStatus().isEqualTo(401)
    }

    @Test
    fun `too many wrong passwords wait, and another person in the same network signs in`() {
        val credentials = """"email":"${UUID.randomUUID()}@example.com","password":"wrong password","refreshTokenDelivery":"BODY""""

        repeat(5) { postToSession("sessions", "{$credentials}").checked("Problem", expectedStatus = 422) }
        val refused = postToSession("sessions", "{$credentials}")

        assertEquals("TOO_MANY_REQUESTS", refused.checked("Problem", expectedStatus = 429)["code"].asString())
        val wait = refused.returnResult(String::class.java).responseHeaders.getFirst(HttpHeaders.RETRY_AFTER)
        assertTrue(checkNotNull(wait).toInt() in 1..60) { wait }
        signInAsOwner()
    }

    @Test
    fun `someone who forgot the password gets a link, and every device signs in again`() {
        val email = "${UUID.randomUUID()}@example.com"
        val phone = postToSession("registrations", """{"name":"Rafael Torres","email":"$email","password":"nhoque de domingo","refreshTokenDelivery":"BODY"}""")
            .checked("Session", expectedStatus = 201)["accessToken"].asString()

        postToSession("password-reset-requests", """{"email":"$email"}""", dashboardUrl).expectStatus().isEqualTo(202)
        val reset = """{"token":"${tokenSentTo(email)}","newPassword":"lasanha de segunda"}"""
        postToSession("password-resets", reset, dashboardUrl).expectStatus().isNoContent()

        assertEquals("RESET_TOKEN_INVALID", postToSession("password-resets", reset, dashboardUrl).checked("Problem", expectedStatus = 422)["code"].asString())
        getAccount(phone).checked("Problem", expectedStatus = 401)
        postToSession("sessions", """{"email":"$email","password":"nhoque de domingo","refreshTokenDelivery":"BODY"}""").checked("Problem", expectedStatus = 422)
        postToSession("sessions", """{"email":"$email","password":"lasanha de segunda","refreshTokenDelivery":"BODY"}""").checked("Session", expectedStatus = 200)
    }

    private fun tokenSentTo(email: String): String {
        val mailbox = RestTestClient.bindToServer().baseUrl(mailboxUrl).build()
        fun read(path: String) = jsonMapper.readTree(mailbox.get().uri(path).exchange().expectBody(String::class.java).returnResult().responseBody)
        val messages = await().atMost(Duration.ofSeconds(10)).until({ read("/api/v1/search?query=to:$email")["messages"] }) { !it.isEmpty }
        val text = read("/api/v1/message/${messages[0]["ID"].asString()}")["Text"].asString()
        assertTrue("$dashboardUrl/reset-password#token=" in text) { text }
        return text.substringAfter("#token=").substringBefore('\n').trim()
    }

    private fun getAccount(accessToken: String) = client.get().uri("/api/account").headers { it.setBearerAuth(accessToken) }.exchange()

    // TODO(bff-panel-config): send it through the BFF.
    private fun upload(content: ByteArray): RestTestClient.ResponseSpec {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(content) {
            override fun getFilename() = "photo.jpg"
        })
        return RestTestClient.bindToServer().baseUrl(backendUrl).build().post().uri("/stores/${store.id}/images")
            .headers { it.setBearerAuth(accessToken) }
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange()
    }

    private fun sampleStore(slug: String): Store = checkNotNull(TemporaryStoresConfig().sampleStores().findBySlug(slug))

    private fun follow(store: Store, cursor: String) = OrderStreamConsumer(url, store.id, cursor, accessToken = accessToken)

    private fun queueCursor(store: Store): String = get(store, "queue", "OrderQueue")["cursor"].asString()

    private fun numberOf(change: ReceivedChange): Int {
        ClientContract.assertFollows("OrderChange", change.data)
        return jsonMapper.readTree(change.data)["order"]["number"].asInt()
    }

    private fun placeOrder(store: Store): Int = sendOrder(store, UUID.randomUUID().toString()).checked("TrackedOrder", expectedStatus = 201)["number"].asInt()

    private fun sendOrder(store: Store, key: String, name: String = CUSTOMER_NAME): RestTestClient.ResponseSpec {
        val order = """
            {"items":[{"productId":"x-salada","options":[],"quantity":1}],"fulfillment":"PICKUP","payment":{"method":"CARD"},
            "expectedTotal":2200,"customer":{"name":"$name","phone":"$CUSTOMER_PHONE"}}
        """
        return client.post().uri("/api/storefront/stores/${store.profile.slug}/orders")
            .header("Idempotency-Key", key)
            .contentType(MediaType.APPLICATION_JSON)
            .body(order)
            .exchange()
    }

    private fun get(store: Store, path: String, schemaName: String, expectedStatus: Int = 200): JsonNode =
        client.get().uri("/api/stores/${store.id}/$path").headers { it.setBearerAuth(accessToken) }.exchange().checked(schemaName, expectedStatus)

    private fun signInAsOwner(): JsonNode {
        val credentials = """{"email":"dono@example.com","password":"example-password","refreshTokenDelivery":"BODY"}"""
        return postToSession("sessions", credentials).checked("Session", expectedStatus = 200)
    }

    private fun postToSession(path: String, body: String, origin: String? = null, cookie: String? = null): RestTestClient.ResponseSpec =
        client.post().uri("/api/auth/$path")
            .headers { headers ->
                origin?.let { headers.set(HttpHeaders.ORIGIN, it) }
                cookie?.let { headers.set(HttpHeaders.COOKIE, it) }
            }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()

    private fun RestTestClient.ResponseSpec.sessionCookie(): String =
        checkNotNull(returnResult(String::class.java).responseHeaders.getFirst(HttpHeaders.SET_COOKIE))

    private fun RestTestClient.ResponseSpec.checked(schemaName: String, expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody!!
        ClientContract.assertFollows(schemaName, body)
        return jsonMapper.readTree(body)
    }
}
