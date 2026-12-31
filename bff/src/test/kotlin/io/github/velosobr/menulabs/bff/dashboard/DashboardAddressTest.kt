package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import java.net.URI

class DashboardAddressTest : BffTest() {

    @Test
    fun `the pages, the files and the images of the stores do not open at the address of the dashboard`() {
        val page = "/${sampleStore.profile.slug}"
        val paths = listOf(page, "$page/checkout", "/api/..$page", "/assets/any.css", "/images/5b1c0f0e-0000-4000-8000-000000000000/320.webp", "/", "/api")

        paths.forEach { get(it, host = "painel.menulabs.example").expectStatus().isNotFound() }
        get(page, host = "PAINEL.menulabs.example").expectStatus().isNotFound()

        assertTrue(backend.requests.isEmpty())
        get(page, host = "menulabs.example").expectStatus().isOk()
    }

    @Test
    fun `the API answers at the address of the dashboard`() {
        backend.answer = { it.respond(204) }
        client.post().uri("/api/auth/sign-out").header(HttpHeaders.HOST, "painel.menulabs.example")
            .contentType(MediaType.APPLICATION_JSON).body("""{"refreshToken":"any"}""").exchange()
            .expectStatus().isNoContent()
    }

    @Test
    fun `no answer of the API is kept in a cache`() {
        listOf("/api/unknown", "/api/stores/unknown/queue", "/api/auth/refresh").forEach { path ->
            get(path, host = "menulabs.example").expectHeader().valueEquals(HttpHeaders.CACHE_CONTROL, "no-store")
        }
        get("/unknown", host = "menulabs.example").expectHeader().valueEquals(HttpHeaders.CACHE_CONTROL, "no-cache")
    }

    @Test
    fun `the default port and the last slash do not change the address`() {
        assertEquals("https://painel.example", DashboardAddress("https://Painel.example:443/").origin)

        val local = DashboardAddress("http://localhost:5173")
        assertEquals("http://localhost:5173", local.origin)
        assertTrue(local.isHost("localhost:5173"))
        assertFalse(local.isHost("localhost:8081"))
        assertFalse(local.isHost(null))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "painel.example", "https://painel.example/entrar", "ftp://painel.example", "https://a@painel.example", "https://painel.example?x=1"])
    fun `an address that is not only an origin is refused`(url: String) {
        assertThrows(IllegalArgumentException::class.java) { DashboardAddress(url) }
    }

    private fun get(path: String, host: String): RestTestClient.ResponseSpec =
        client.get().uri(URI("$baseUrl$path")).header(HttpHeaders.HOST, host).exchange()
}
