package io.github.velosobr.menulabs.bff.error

import io.github.velosobr.menulabs.bff.BffTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.boot.test.context.TestComponent
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@Import(FailingController::class)
class ErrorContractTest : BffTest() {

    @Test
    fun `unknown route`() {
        get("/unknown/secret-token", 404, """{"status":404,"title":"Not Found","code":"NOT_FOUND"}""")
    }

    @Test
    fun `unexpected failure hides the reason`() {
        get("/failures/unexpected", 500, """{"status":500,"title":"Internal Server Error","code":"INTERNAL_ERROR"}""")
    }

    @ParameterizedTest
    @CsvSource(
        "405, 405, METHOD_NOT_ALLOWED",
        "406, 406, NOT_ACCEPTABLE",
        "413, 413, CONTENT_TOO_LARGE",
        "415, 415, UNSUPPORTED_MEDIA_TYPE",
        "429, 429, TOO_MANY_REQUESTS",
        "416, 400, BAD_REQUEST",
        "499, 400, BAD_REQUEST",
        "501, 500, INTERNAL_ERROR",
    )
    fun `every status has a code of the contract`(raised: Int, expectedStatus: Int, expectedCode: String) {
        client.get().uri("/failures/$raised").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody()
            .jsonPath("$.status").isEqualTo(expectedStatus)
            .jsonPath("$.code").isEqualTo(expectedCode)
    }

    private fun get(uri: String, expectedStatus: Int, expectedBody: String) {
        client.get().uri(uri).accept(MediaType.TEXT_HTML, MediaType.ALL).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody().json(expectedBody, JsonCompareMode.STRICT)
    }
}

@TestComponent
@RestController
class FailingController {

    @GetMapping("/failures/unexpected")
    fun fail(): Nothing = error("internal reason")

    @GetMapping("/failures/{status:\\d+}")
    fun failWith(@PathVariable status: Int): Nothing = throw ResponseStatusException(HttpStatusCode.valueOf(status))
}
