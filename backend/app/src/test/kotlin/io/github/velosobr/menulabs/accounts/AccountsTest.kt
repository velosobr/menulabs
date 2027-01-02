package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.BackendTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

const val PASSWORD = "pastel de queijo"

abstract class AccountsTest : BackendTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    protected val email = "owner-${UUID.randomUUID()}@example.com"

    protected fun register(email: String = this.email, password: String = PASSWORD, name: String = "Marina Teste") =
        post("/auth/registrations", """{"name":"$name","email":"$email","password":"$password"}""")

    protected fun signIn(email: String = this.email, password: String = PASSWORD) =
        post("/auth/sessions", """{"email":"$email","password":"$password"}""")

    protected fun openSession(email: String = this.email): JsonNode = register(email).json(expectedStatus = 201)

    protected fun sessionWithOldPassword(session: JsonNode = openSession()): JsonNode {
        jdbcClient.sql("UPDATE accounts.sessions SET authenticated_at = now() - interval '6 minutes' WHERE user_id = ?")
            .param(accountIdOf(session["accessToken"].asString()))
            .update()
        return renewed(session["refreshToken"].asString())
    }

    protected fun renewed(refreshToken: String): JsonNode = post("/auth/refresh", """{"refreshToken":"$refreshToken"}""").json(expectedStatus = 200)

    protected fun getAccount(accessToken: String?): RestTestClient.ResponseSpec =
        client.get().uri("/account").headers { headers -> accessToken?.let(headers::setBearerAuth) }.exchange()

    protected fun post(path: String, body: String, accessToken: String? = null, key: String? = "${UUID.randomUUID()}"): RestTestClient.ResponseSpec =
        client.post().uri(path)
            .headers { headers -> accessToken?.let(headers::setBearerAuth) }
            .headers { headers -> key?.let { headers.set("Idempotency-Key", it) } }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()

    protected fun RestTestClient.ResponseSpec.json(expectedStatus: Int): JsonNode {
        val body = expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody
        return parse(requireNotNull(body))
    }

    protected fun parse(content: String): JsonNode = JsonMapper.shared().readTree(content)

    protected val JsonNode.accessToken: String get() = this["accessToken"].asString()

    protected val JsonNode.refreshToken: String get() = this["refreshToken"].asString()
}
