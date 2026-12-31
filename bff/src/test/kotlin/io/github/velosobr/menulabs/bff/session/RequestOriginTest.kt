package io.github.velosobr.menulabs.bff.session

import io.github.velosobr.menulabs.bff.DASHBOARD_URL
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

private val otherOrigins = listOf(
    "https://menulabs.example",
    "https://loja.painel.menulabs.example",
    "https://painel.menulabs.example.evil.example",
    "http://painel.menulabs.example",
    "https://painel.menulabs.example:8443",
    "null",
    "",
)

class RequestOriginTest : SessionTest() {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    @TestFactory
    fun `attack on`(): List<DynamicTest> {
        val paths = handlerMapping.handlerMethods.keys.flatMap { it.patternValues }.filter { it.startsWith("/api/auth/") }
        assertTrue(paths.size >= 6) { "$paths" }

        return paths.flatMap { path ->
            otherOrigins.map { origin ->
                dynamicTest("$path from '$origin'") {
                    backend.reset()
                    val answer = post(path.removePrefix("/api/auth/"), signInRequest("COOKIE"), origin, REFRESH_TOKEN)

                    assertEquals("FORBIDDEN", answer.json("Problem", 403)["code"].asString())
                    answer.expectHeader().doesNotExist(HttpHeaders.SET_COOKIE)
                    answer.expectHeader().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)
                    assertTrue(backend.requests.isEmpty())
                }
            } + listOf(MediaType.TEXT_PLAIN, MediaType.APPLICATION_FORM_URLENCODED).map { type ->
                dynamicTest("$path as $type") {
                    backend.reset()
                    client.post().uri(path).header(HttpHeaders.ORIGIN, DASHBOARD_URL).header(HttpHeaders.COOKIE, "$SESSION_COOKIE=$REFRESH_TOKEN")
                        .contentType(type).body("{}").exchange()
                        .expectStatus().isEqualTo(415)
                    assertTrue(backend.requests.isEmpty())
                }
            }
        }
    }

    @Test
    fun `no other origin may read the API`() {
        listOf("/api/auth/refresh", "/api/account", "/api/stores/any/queue").forEach { path ->
            client.method(HttpMethod.OPTIONS).uri(path)
                .header(HttpHeaders.ORIGIN, "https://evil.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .exchange()
                .expectHeader().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)
                .expectHeader().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS)
        }
    }
}
