package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.orders.OrderStreamConsumer
import io.github.velosobr.menulabs.orders.OrdersTest
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.mock.env.MockEnvironment
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.util.UUID

private val publicRoutes = setOf(
    "POST /auth/registrations",
    "POST /auth/sessions",
    "POST /auth/refresh",
    "POST /auth/sign-out",
    "POST /stores/{storeId}/orders",
    "GET /images/{imageId:[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}}/{width:[0-9]{1,4}}.webp",
)

@TestPropertySource(properties = ["menulabs.auth.store-access-check=true"])
class StoreAccessTest : OrdersTest() {

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Autowired
    private lateinit var sessionRepository: SessionRepository

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    private lateinit var session: JsonNode
    private lateinit var accessToken: String

    @BeforeEach
    fun createOwner() {
        session = register()
        accessToken = session["accessToken"].asString()
        storeMemberRepository.insertOwner(userId(), StoreId(store))
    }

    @Test
    fun `the owner follows the store`() {
        val order = placeOrder()

        assertEquals(order["id"], send(HttpMethod.GET, "/stores/$store/queue", accessToken).json(200)["orders"][0]["id"])
        send(HttpMethod.GET, "/stores/$store/order-changes?after=0", accessToken).expectStatus().isOk
        consume().use { assertEquals("1", it.nextChange().cursor) }
    }

    @TestFactory
    fun `attack on`(): List<DynamicTest> {
        val routes = handlerMapping.handlerMethods.keys
            .flatMap { mapping -> mapping.methodsCondition.methods.flatMap { method -> mapping.patternValues.map { "$method $it" } } }
            .filterNot { it in publicRoutes || " /v3/api-docs" in it || " /swagger-ui" in it }
        assertTrue(routes.count { "/stores/{storeId}" in it } >= 3) { "$routes" }

        return routes.flatMap { route ->
            val method = HttpMethod.valueOf(route.substringBefore(' '))
            val path = route.substringAfter(' ')
            listOfNotNull(
                dynamicTest("$route without a session") { assertCode("UNAUTHORIZED", 401, send(method, path.inStore(store), accessToken = null)) },
                dynamicTest("$route with the token of another store") {
                    placeOrder(otherStore)
                    val existing = send(method, path.inStore(otherStore), accessToken).json(expectedStatus = 404)
                    val unknown = send(method, path.inStore(UUID.randomUUID()), accessToken).json(expectedStatus = 404)
                    assertEquals(parse("""{"status":404,"title":"Not Found","code":"NOT_FOUND"}"""), existing)
                    assertEquals(unknown, existing)
                }.takeIf { path.startsWith("/stores/{storeId}") },
            )
        }
    }

    @Test
    fun `a route that a module forgot to declare is closed`() {
        assertCode("UNAUTHORIZED", 401, send(HttpMethod.GET, "/unknown", accessToken = null))
        assertCode("NOT_FOUND", 404, send(HttpMethod.GET, "/unknown", accessToken))
        assertCode("NOT_FOUND", 404, send(HttpMethod.GET, "/stores/not-an-id/queue", accessToken))
    }

    @Test
    fun `a customer places an order without an account`() {
        placeOrder(otherStore)
    }

    @Test
    fun `signing out ends the open stream before the next order`() {
        consume().use { consumer ->
            postTo("/auth/sign-out", """{"refreshToken":"${session["refreshToken"].asString()}"}""").expectStatus().isNoContent
            placeOrder()

            assertStreamEnded(consumer)
        }
    }

    @Test
    fun `an idle stream ends within five seconds after the member leaves the store`() {
        consume().use { consumer ->
            postgres.ownerDataSource().use { JdbcTemplate(it).update("DELETE FROM accounts.store_members WHERE user_id = ?", userId().value) }

            assertStreamEnded(consumer)
        }
    }

    @Test
    fun `an open stream outlives the access token`() {
        val shortToken = sign(claimsOf(accessToken), expiresAt = Instant.now().plusSeconds(2))
        consume(shortToken).use { consumer ->
            Thread.sleep(2500)
            assertCode("UNAUTHORIZED", 401, send(HttpMethod.GET, "/stores/$store/queue", shortToken))
            placeOrder()

            assertEquals("1", consumer.nextChange().cursor)
        }
    }

    @Test
    fun `only the local profile turns the check off`() {
        val properties = AuthProperties(storeAccessCheck = false)

        val failure = assertThrows(IllegalStateException::class.java) {
            MemberStoreAccess(properties, MockEnvironment(), sessionRepository, storeMemberRepository)
        }

        assertTrue(failure.message.orEmpty().contains("menulabs.auth.store-access-check"))
        MemberStoreAccess(properties, MockEnvironment().apply { setActiveProfiles("local") }, sessionRepository, storeMemberRepository)
    }

    private fun assertStreamEnded(consumer: OrderStreamConsumer) {
        assertTrue(consumer.awaitEnd(timeoutSeconds = 5))
        assertThrows(IllegalStateException::class.java) { consumer.nextChange(timeoutSeconds = 0) }
    }

    private fun consume(accessToken: String = this.accessToken) = OrderStreamConsumer(baseUrl, store, lastEventId = "0", accessToken)

    private fun register(): JsonNode =
        postTo("/auth/registrations", """{"name":"Marina Teste","email":"${UUID.randomUUID()}@example.com","password":"$PASSWORD"}""")
            .json(expectedStatus = 201)

    private fun postTo(path: String, body: String): RestTestClient.ResponseSpec =
        client.post().uri(path).contentType(MediaType.APPLICATION_JSON).body(body).exchange()

    private fun send(method: HttpMethod, path: String, accessToken: String?): RestTestClient.ResponseSpec =
        client.method(method).uri(path).headers { headers -> accessToken?.let(headers::setBearerAuth) }.exchange()

    private fun userId() = UserId(UUID.fromString(claimsOf(accessToken)["sub"].asString()))

    private fun String.inStore(storeId: UUID) = replace("{storeId}", "$storeId")

    private fun assertCode(code: String, status: Int, response: RestTestClient.ResponseSpec) {
        assertEquals(code, response.json(status)["code"].asString())
    }
}

class StoreAccessTurnedOffTest : OrdersTest() {

    @Test
    fun `the local environment works without a token, and a new account owns the sample stores`() {
        placeOrder()
        assertEquals(1, get("queue").json(expectedStatus = 200)["orders"].size())

        val accessToken = client.post().uri("/auth/registrations").contentType(MediaType.APPLICATION_JSON)
            .body("""{"name":"Marina Teste","email":"${UUID.randomUUID()}@example.com","password":"$PASSWORD"}""")
            .exchange().json(expectedStatus = 201)["accessToken"].asString()
        val account = client.get().uri("/account").headers { it.setBearerAuth(accessToken) }.exchange().json(expectedStatus = 200)

        assertEquals(
            listOf("b0a5a270-0000-4000-8000-000000000027", "b0a5a270-0000-4000-8000-000000000028"),
            account["stores"].texts("id"),
        )
    }
}
