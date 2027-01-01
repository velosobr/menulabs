package io.github.velosobr.menulabs.app.core.data

import io.github.velosobr.menulabs.app.apiContract
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource

@Serializable
private data class Thing(val id: String)

@OptIn(ExperimentalCoroutinesApi::class)
class ApiClientTest {

    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun `sends the app version to the address of the API`() = runTest {
        val result = client { respond("""{"id":"a"}""") }.requestJson<Thing>("thing")

        assertEquals(ApiResult.Success(Thing("a")), result)
        assertEquals("https://api.example.com/api/thing", requests.single().url.toString())
        assertEquals("android/1.4.0", requests.single().headers["Client-Version"])
    }

    @Test
    fun `ignores a field that this version does not know`() = runTest {
        val result = client { respond("""{"id":"a","new":{"x":1}}""") }.requestJson<Thing>("thing")

        assertEquals(ApiResult.Success(Thing("a")), result)
    }

    @ParameterizedTest
    @CsvSource(
        "problem-unauthorized, 401, UNAUTHORIZED",
        "problem-store-blocked, 403, STORE_BLOCKED",
        "problem-not-found, 404, NOT_FOUND",
        "problem-app-update-required, 410, APP_UPDATE_REQUIRED",
        "problem-too-many-requests, 429, TOO_MANY_REQUESTS",
        "problem-service-unavailable, 503, SERVICE_UNAVAILABLE",
    )
    fun `reads the problems of the contract`(example: String, status: Int, error: ApiError) = runTest {
        val body = contractExample(example).toString()

        assertFailure(error) { respondError(HttpStatusCode.fromValue(status), body) }
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "409 | {\"status\":409,\"title\":\"Conflict\",\"code\":\"NEW_CODE\"} | UNKNOWN",
            "502 | <html>                                                   | SERVICE_UNAVAILABLE",
            "500 | ''                                                       | UNKNOWN",
            "200 | {\"id\":null}                                            | INVALID_RESPONSE",
            "200 | <html>                                                   | INVALID_RESPONSE",
        ],
    )
    fun `turns any unexpected answer into a known error`(status: Int, body: String, error: ApiError) = runTest {
        assertFailure(error) { respond(body, HttpStatusCode.fromValue(status)) }
    }

    @ParameterizedTest
    @CsvSource("5, 5000", ", 1000")
    fun `repeats a temporary failure once, after the time the API asked for`(retryAfter: String?, waited: Long) = runTest {
        val headers = retryAfter?.let { headersOf("Retry-After", it) } ?: headersOf()

        assertFailure(ApiError.SERVICE_UNAVAILABLE) { respond("", HttpStatusCode.ServiceUnavailable, headers) }

        assertEquals(2, requests.size)
        assertEquals(waited, currentTime)
    }

    @Test
    fun `does not make the user wait for a long pause`() = runTest {
        assertFailure(ApiError.SERVICE_UNAVAILABLE) {
            respond("", HttpStatusCode.ServiceUnavailable, headersOf("Retry-After", "3600"))
        }

        assertEquals(1, requests.size)
    }

    @Test
    fun `repeats once without a connection`() = runTest {
        assertFailure(ApiError.NETWORK) { throw IOException("unreachable") }

        assertEquals(2, requests.size)
    }

    @Test
    fun `gives up on a server that takes too long`() = runTest {
        assertFailure(ApiError.NETWORK) { awaitCancellation() }

        assertEquals(2, requests.size)
        assertEquals(21_000, currentTime)
    }

    @ParameterizedTest
    @ValueSource(ints = [401, 404, 429, 500])
    fun `does not repeat a definitive answer`(status: Int) = runTest {
        client { respondError(HttpStatusCode.fromValue(status)) }.requestJson<Thing>("thing")

        assertEquals(1, requests.size)
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun `never repeats a write`(connected: Boolean) = runTest {
        client { if (connected) respondError(HttpStatusCode.ServiceUnavailable) else throw IOException("unreachable") }
            .requestJson<Thing>("thing") { method = HttpMethod.Post }

        assertEquals(1, requests.size)
    }

    @ParameterizedTest
    @EnumSource(ApiError::class, mode = EnumSource.Mode.EXCLUDE, names = ["NETWORK", "INVALID_RESPONSE", "UNKNOWN"])
    fun `only knows codes of the contract`(error: ApiError) {
        val problemCodes = apiContract.resolve("openapi.yaml").readText()
            .substringAfter("\n    ProblemCode:").substringBefore("\n    ErrorCode:")
            .lines().map { it.trim().removePrefix("- ") }

        assertEquals(1, problemCodes.count { it == error.name })
    }

    private suspend fun TestScope.assertFailure(error: ApiError, answer: MockRequestHandler) {
        assertEquals(error, (client(answer).requestJson<Thing>("thing") as ApiResult.Failure).error)
    }

    private fun TestScope.client(answer: MockRequestHandler): HttpClient {
        val config = MockEngineConfig().apply {
            dispatcher = StandardTestDispatcher(testScheduler)
            reuseHandlers = true
            addHandler { request ->
                requests += request
                answer(request)
            }
        }
        return createApiClient("https://api.example.com/api", "android/1.4.0", MockEngine(config))
    }
}
