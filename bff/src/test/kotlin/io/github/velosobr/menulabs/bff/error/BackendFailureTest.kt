package io.github.velosobr.menulabs.bff.error

import com.sun.net.httpserver.HttpExchange
import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.respond
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertTimeout
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.boot.test.context.TestComponent
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.service.annotation.PostExchange
import org.springframework.web.service.registry.ImportHttpServices
import java.time.Duration

private const val INTERNAL_ERROR = """{"status":500,"title":"Internal Server Error","code":"INTERNAL_ERROR"}"""
private const val SERVICE_UNAVAILABLE = """{"status":503,"title":"Service Unavailable","code":"SERVICE_UNAVAILABLE"}"""

@Import(SampleConfiguration::class, SampleController::class)
class BackendFailureTest : BffTest() {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        textBlock = """
            403 | {"status":403,"title":"Forbidden","code":"STORE_BLOCKED"}
            404 | {"status":404,"title":"Not Found","code":"NOT_FOUND"}
            409 | {"status":409,"title":"Conflict","code":"EDIT_CONFLICT"}
            422 | {"status":422,"title":"Unprocessable Content","code":"RULE_VIOLATION","errors":[{"code":"GROUP_BELOW_MIN","path":"items[0].options.toppings","params":{"min":1,"actual":0}}]}""",
    )
    fun `an error of the contract reaches the client unchanged`(status: Int, problem: String) {
        backend.answer = { it.respond(status, problem, "application/problem+json") }

        assertProblem(status, problem)
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        textBlock = """
            500 | {"status":500,"title":"Internal Server Error","code":"INTERNAL_ERROR"}
            500 | {"status":500,"title":"Internal Server Error","code":"NOT_FOUND"}
            409 | {"status":409,"title":"Conflict","code":"UNKNOWN_CODE"}
            422 | {"status":422,"title":"Unprocessable Content","code":"RULE_VIOLATION","errors":[{"code":"UNKNOWN_CODE"}]}
            422 | {"status":422,"title":"Unprocessable Content","code":"RULE_VIOLATION","errors":[{"code":"BELOW_MINIMUM_ORDER","params":{"name":"text"}}]}
            404 | {"status":409,"title":"Conflict","code":"EDIT_CONFLICT"}
            405 | {"status":405,"title":"Method Not Allowed","code":"METHOD_NOT_ALLOWED"}
            404 | <html>Not Found</html>
            404 | null
            404 | ''
            200 | {"unexpected":true}
            200 | <html>OK</html>""",
    )
    fun `anything else becomes an internal error`(status: Int, body: String) {
        backend.answer = { it.respond(status, body) }

        assertProblem(500, INTERNAL_ERROR)
    }

    @ParameterizedTest
    @CsvSource("502", "503", "504")
    fun `an unavailable backend asks the client to wait`(status: Int) {
        backend.answer = { it.respond(status) }

        assertUnavailable()
    }

    @Test
    fun `a request is never repeated`() {
        backend.answer = HttpExchange::close

        assertUnavailable()
        assertEquals(1, backend.requests.size)
    }

    @Test
    fun `a backend that does not answer is abandoned`() {
        backend.answer = { Thread.sleep(Duration.ofSeconds(30)) }

        assertTimeout(Duration.ofSeconds(8)) { assertUnavailable() }
    }

    @Test
    fun `the time limit includes the whole body`() {
        backend.answer = { exchange ->
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, 0)
            repeat(60) {
                exchange.responseBody.write(' '.code)
                exchange.responseBody.flush()
                Thread.sleep(500)
            }
        }

        assertTimeout(Duration.ofSeconds(8)) { assertUnavailable() }
    }

    private fun assertUnavailable() {
        assertProblem(503, SERVICE_UNAVAILABLE).valueEquals(HttpHeaders.RETRY_AFTER, "5")
    }

    private fun assertProblem(expectedStatus: Int, expectedBody: String) =
        client.post().uri("/sample").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .also { it.expectBody().json(expectedBody, JsonCompareMode.STRICT) }
            .expectHeader()
}

data class Sample(val name: String)

interface SampleApi {

    @PostExchange("/sample")
    fun createSample(): Sample
}

@TestConfiguration(proxyBeanMethods = false)
@ImportHttpServices(group = "backend", types = [SampleApi::class])
class SampleConfiguration

@TestComponent
@RestController
class SampleController(private val sampleApi: SampleApi) {

    @PostMapping("/sample")
    fun create() = sampleApi.createSample()
}
