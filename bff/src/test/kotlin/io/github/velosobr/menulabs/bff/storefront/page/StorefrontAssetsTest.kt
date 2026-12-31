package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.backendOrder
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class StorefrontAssetsTest : BffTest() {

    @Autowired
    private lateinit var assets: StorefrontAssets

    @ParameterizedTest
    @CsvSource(
        "storefront.css, text/css",
        "storefront.js,  text/javascript",
        "icons.svg,      image/svg+xml",
        "figtree.woff2,  font/woff2",
        "gabarito.woff2, font/woff2",
    )
    fun `each file is kept by the browser, because its name changes with its content`(name: String, type: String) {
        get(assets.urlOf(name))
            .expectStatus().isOk()
            .expectHeader().contentTypeCompatibleWith(type)
            .expectHeader().valueEquals(HttpHeaders.CACHE_CONTROL, "max-age=31536000, public")
    }

    @Test
    fun `an unknown file follows the error contract and is not kept`() {
        get("/assets/storefront-OLD.css")
            .expectStatus().isNotFound()
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectHeader().doesNotExist(HttpHeaders.CACHE_CONTROL)
    }

    @Test
    fun `the styles are compressed`() {
        assertEquals("gzip", encodingOf(assets.urlOf("storefront.css")))
    }

    @Test
    fun `the pages are compressed`() {
        assertEquals("gzip", encodingOf("/brasa-27"))
    }

    @Test
    fun `the API is not compressed`() {
        backend.answer = { it.respond(200, """{"orders":[${List(5) { backendOrder() }.joinToString()}],"cursor":"5"}""") }

        assertNull(encodingOf("/api/stores/${sampleStore.id}/queue"))
    }

    private fun get(uri: String): RestTestClient.ResponseSpec = client.get().uri(uri).exchange()

    // RestTestClient decompresses the answer and hides the header.
    private fun encodingOf(uri: String): String? {
        val request = HttpRequest.newBuilder(URI("$baseUrl$uri")).header(HttpHeaders.ACCEPT_ENCODING, "gzip")
            .header(HttpHeaders.AUTHORIZATION, "Bearer $ACCESS_TOKEN")
            .build()
        val response = HttpClient.newHttpClient().use { it.send(request, HttpResponse.BodyHandlers.ofByteArray()) }
        assertEquals(200, response.statusCode())
        assertTrue(response.body().size > 1024)
        return response.headers().firstValue(HttpHeaders.CONTENT_ENCODING).orElse(null)
    }
}
