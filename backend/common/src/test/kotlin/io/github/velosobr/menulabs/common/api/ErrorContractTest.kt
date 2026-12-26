package io.github.velosobr.menulabs.common.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrorContractTest {

    @LocalServerPort
    private var port = 0

    private lateinit var client: RestTestClient

    @BeforeEach
    fun setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }

    @Test
    fun `unknown route`() {
        val problem = get("/unknown/secret-token", expectedStatus = 404)

        assertEquals(json("""{"status":404,"title":"Not Found","code":"NOT_FOUND"}"""), problem)
    }

    @Test
    fun `method not accepted`() {
        val problem = client.delete().uri("/samples").exchange().problem(expectedStatus = 405)

        assertEquals("METHOD_NOT_ALLOWED", problem["code"].asString())
    }

    @Test
    fun `every invalid field is listed with its path`() {
        val problem = post("""{"name":"too long","items":[{"quantity":1},{"quantity":0}]}""")

        assertEquals("VALIDATION_FAILED", problem["code"].asString())
        assertEquals(
            setOf(json("""{"code":"INVALID_FIELD","path":"name"}"""), json("""{"code":"INVALID_FIELD","path":"items[1].quantity"}""")),
            problem["errors"].toSet(),
        )
    }

    @Test
    fun `invalid request parameter is listed with its name`() {
        val problem = get("/samples?pageSize=101", expectedStatus = 400)

        assertEquals("VALIDATION_FAILED", problem["code"].asString())
        assertEquals(json("""[{"code":"INVALID_FIELD","path":"pageSize"}]"""), problem["errors"])
    }

    @Test
    fun `unreadable body is not repeated`() {
        val problem = post("""{"name": secret-value""")

        assertEquals("BAD_REQUEST", problem["code"].asString())
        assertFalse(problem.toString().contains("secret"))
    }

    @Test
    fun `parameter of the wrong type is not repeated`() {
        val problem = get("/samples?pageSize=secret-value", expectedStatus = 400)

        assertEquals("BAD_REQUEST", problem["code"].asString())
        assertFalse(problem.toString().contains("secret"))
    }

    @Test
    fun `unexpected failure hides the reason`() {
        val problem = get("/failure", expectedStatus = 500)

        assertEquals(json("""{"status":500,"title":"Internal Server Error","code":"INTERNAL_ERROR"}"""), problem)
    }

    @Test
    fun `error raised before the controllers has the same format`() {
        val problem = get("/rejected-by-filter", expectedStatus = 403)

        assertEquals(json("""{"status":403,"title":"Forbidden","code":"FORBIDDEN"}"""), problem)
    }

    private fun get(uri: String, expectedStatus: Int): JsonNode =
        client.get().uri(uri).accept(MediaType.TEXT_HTML, MediaType.ALL).exchange().problem(expectedStatus)

    private fun post(body: String): JsonNode =
        client.post().uri("/samples").contentType(MediaType.APPLICATION_JSON).body(body).exchange().problem(expectedStatus = 400)

    private fun RestTestClient.ResponseSpec.problem(expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody(String::class.java)
            .returnResult()
            .responseBody
        return json(requireNotNull(body))
    }

    private fun json(content: String): JsonNode = JsonMapper.shared().readTree(content)
}
