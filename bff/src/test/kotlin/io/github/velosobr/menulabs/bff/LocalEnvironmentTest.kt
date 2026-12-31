package io.github.velosobr.menulabs.bff

import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.dashboard.OrderStreamConsumer
import io.github.velosobr.menulabs.bff.dashboard.ReceivedChange
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.TemporaryStoresConfig
import org.jsoup.Jsoup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.core.io.ByteArrayResource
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
    private val client = RestTestClient.bindToServer().baseUrl(url).build()
    private val jsonMapper = JsonMapper()
    private val store = sampleStore("brasa-27")
    private val otherStore = sampleStore("massa-da-praca")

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

    // TODO(bff-panel-config): send it through the BFF.
    private fun upload(content: ByteArray): RestTestClient.ResponseSpec {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(content) {
            override fun getFilename() = "photo.jpg"
        })
        return RestTestClient.bindToServer().baseUrl(backendUrl).build().post().uri("/stores/${store.id}/images")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange()
    }

    private fun sampleStore(slug: String): Store = checkNotNull(TemporaryStoresConfig().sampleStores().findBySlug(slug))

    private fun follow(store: Store, cursor: String) = OrderStreamConsumer(url, store.id, cursor)

    private fun queueCursor(store: Store): String = get(store, "queue", "OrderQueue")["cursor"].asString()

    private fun numberOf(change: ReceivedChange): Int {
        ClientContract.assertFollows("OrderChange", change.data)
        return jsonMapper.readTree(change.data)["order"]["number"].asInt()
    }

    private fun placeOrder(store: Store): Int {
        val order = """
            {"items":[{"productId":"x-salada","options":[],"quantity":1}],"fulfillment":"PICKUP","payment":{"method":"CARD"},
            "expectedTotal":2200,"customer":{"name":"$CUSTOMER_NAME","phone":"$CUSTOMER_PHONE"}}
        """
        val answer = client.post().uri("/api/storefront/stores/${store.profile.slug}/orders")
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .body(order)
            .exchange()
        return answer.checked("TrackedOrder", expectedStatus = 201)["number"].asInt()
    }

    private fun get(store: Store, path: String, schemaName: String, expectedStatus: Int = 200): JsonNode =
        client.get().uri("/api/stores/${store.id}/$path").exchange().checked(schemaName, expectedStatus)

    private fun RestTestClient.ResponseSpec.checked(schemaName: String, expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody!!
        ClientContract.assertFollows(schemaName, body)
        return jsonMapper.readTree(body)
    }
}
