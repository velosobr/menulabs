package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.sampleStore
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import io.github.velosobr.menulabs.bff.session.SessionTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import java.util.UUID

private const val UNKNOWN_STORE = "b0a5a270-0000-4000-8000-00000000ffff"

private val publicRoutes = setOf(
    "POST /api/auth/registrations",
    "POST /api/auth/sessions",
    "POST /api/auth/refresh",
    "POST /api/auth/sign-out",
    "POST /api/auth/password-reset-requests",
    "POST /api/auth/password-resets",
    "POST /api/storefront/stores/{slug}/orders",
)

class DashboardIdentityTest : SessionTest() {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    private val protectedRoutes: List<String>
        get() = handlerMapping.handlerMethods.keys
            .flatMap { mapping -> mapping.methodsCondition.methods.flatMap { method -> mapping.patternValues.map { "$method $it" } } }
            .filter { " /api/" in it && it !in publicRoutes }

    @TestFactory
    fun `attack on`(): List<DynamicTest> {
        assertTrue(protectedRoutes.size >= 5) { "$protectedRoutes" }

        return protectedRoutes.flatMap { route ->
            listOf(null, "", "Bearer", "Bearer ", "Basic ZG9ubzpzZW5oYQ==", "Bearer two tokens", ACCESS_TOKEN).map { authorization ->
                dynamicTest("$route with '$authorization'") {
                    backend.reset()
                    val answers = listOf(sampleStore.id, UNKNOWN_STORE).map { send(route, it, authorization).json("Problem", 401) }

                    assertEquals("UNAUTHORIZED", answers.first()["code"].asString())
                    assertEquals(answers.first(), answers.last())
                    assertTrue(backend.requests.isEmpty())
                }
            }
        }
    }

    @TestFactory
    fun `the backend receives the token of`(): List<DynamicTest> = protectedRoutes.map { route ->
        dynamicTest(route) {
            backend.reset()
            backend.answer = { it.respond(404, """{"status":404,"title":"Not Found","code":"NOT_FOUND"}""", "application/problem+json") }

            val ofSomeoneElse = send(route, sampleStore.id, "Bearer $ACCESS_TOKEN").json("Problem", 404)
            assertEquals(listOf("Bearer $ACCESS_TOKEN"), backend.requests.single().headers[HttpHeaders.AUTHORIZATION])

            if ("{storeId}" in route) assertEquals(send(route, UNKNOWN_STORE, "Bearer $ACCESS_TOKEN").json("Problem", 404), ofSomeoneElse)
        }
    }

    @ParameterizedTest
    @CsvSource("refresh", "sign-out", "sessions", "registrations")
    fun `a session route does not send the token to the backend`(path: String) {
        answerWithSession()

        val body = when (path) {
            "sessions" -> signInRequest("BODY")
            "registrations" -> registerRequest("BODY")
            else -> """{"refreshToken":"example"}"""
        }
        send("POST /api/auth/$path", sampleStore.id, "Bearer $ACCESS_TOKEN", body)

        assertFalse(HttpHeaders.AUTHORIZATION in backend.requests.single().headers)
    }

    @Test
    fun `the order of a customer and an image do not send the token to the backend`() {
        client.post().uri("/api/storefront/stores/${sampleStore.profile.slug}/orders")
            .headers { it.setBearerAuth(ACCESS_TOKEN) }
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"items":[],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":0,"customer":{"name":"A","phone":"B"}}""")
            .exchange()
        client.get().uri("/images/${UUID.randomUUID()}/320.webp").headers { it.setBearerAuth(ACCESS_TOKEN) }.exchange()

        assertEquals(2, backend.requests.size)
        assertTrue(backend.requests.none { HttpHeaders.AUTHORIZATION in it.headers || HttpHeaders.COOKIE in it.headers })
    }

    private fun send(route: String, storeId: String, authorization: String?, body: String = """{"password":"costela na brasa"}"""): RestTestClient.ResponseSpec {
        val method = HttpMethod.valueOf(route.substringBefore(' '))
        val request = client.method(method).uri(route.substringAfter(' ').replace("{storeId}", storeId) + if ("order-changes" in route) "?after=0" else "")
            .headers { headers -> authorization?.let { headers.set(HttpHeaders.AUTHORIZATION, it) } }
        return if (method == HttpMethod.GET) request.exchange() else request.contentType(MediaType.APPLICATION_JSON).body(body).exchange()
    }
}
