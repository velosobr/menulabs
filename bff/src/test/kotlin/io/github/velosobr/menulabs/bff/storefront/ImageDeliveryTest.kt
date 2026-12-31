package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.respond
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders

private const val IMAGE = "/images/5b1c0f0e-0000-4000-8000-000000000000/320.webp"

class ImageDeliveryTest : BffTest() {

    @Test
    fun `a browser receives the image of the backend and keeps it for a year`() {
        val content = byteArrayOf(0, -1, 127, -128)
        backend.answer = { exchange ->
            exchange.responseHeaders.add("Content-Type", "image/webp")
            exchange.sendResponseHeaders(200, content.size.toLong())
            exchange.responseBody.write(content)
        }

        val answer = client.get().uri(IMAGE).header(HttpHeaders.ACCEPT, "image/avif,image/webp,*/*;q=0.8").exchange()
            .expectStatus().isOk
            .expectHeader().contentType("image/webp")
            .expectHeader().valueEquals(HttpHeaders.CACHE_CONTROL, "max-age=31536000, public, immutable")
            .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
            .expectHeader().doesNotExist(HttpHeaders.SET_COOKIE)
            .expectBody(ByteArray::class.java).returnResult().responseBody

        assertArrayEquals(content, answer)
        assertEquals(listOf(IMAGE), backend.requests.map { it.path })
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        textBlock = """
            404 | {"status":404,"title":"Not Found","code":"NOT_FOUND"} | 404
            500 | {"status":500,"title":"Internal Server Error","code":"INTERNAL_ERROR"} | 500
            503 | {"status":503,"title":"Service Unavailable","code":"SERVICE_UNAVAILABLE"} | 503""",
    )
    fun `a failure is not kept`(status: Int, problem: String, expectedStatus: Int) {
        backend.answer = { it.respond(status, problem, "application/problem+json") }

        client.get().uri(IMAGE).header(HttpHeaders.ACCEPT, "image/avif,image/webp,*/*;q=0.8").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectHeader().doesNotExist(HttpHeaders.CACHE_CONTROL)
            .expectBody().json(problem)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "/images/not-an-id/320.webp",
            "/images/5b1c0f0e-0000-4000-8000-000000000000/320.jpg",
            "/images/5b1c0f0e-0000-4000-8000-000000000000/99999.webp",
            "/images/5b1c0f0e-0000-4000-8000-000000000000",
        ],
    )
    fun `an address of another form never reaches the backend`(path: String) {
        client.get().uri(path).exchange().expectStatus().isNotFound

        assertEquals(0, backend.requests.size)
    }
}
