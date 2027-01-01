package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.accounts.TestInbox
import io.github.velosobr.menulabs.administratorDataSource
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.orders.OrderStreamConsumer
import io.github.velosobr.menulabs.sample.SampleMenu
import io.github.velosobr.menulabs.sample.SampleSettings
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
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
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode
import java.util.UUID

private const val ORDER = """
    {"items":[{"productId":"x-salada","quantity":1}],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":2200,
     "customer":{"name":"Marina Teste","phone":"+5511900000000"}}
"""

@ActiveProfiles("local")
class StoreBlockTest : AdminTest() {

    @Autowired
    private lateinit var sampleMenu: SampleMenu

    @Autowired
    private lateinit var sampleSettings: SampleSettings

    @Autowired
    private lateinit var inbox: TestInbox

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var storeOperations: StoreOperations

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    private lateinit var owner: String
    private lateinit var store: String

    @BeforeEach
    fun openStore() {
        owner = register().json(expectedStatus = 201).accessToken
        store = openStoreOf(owner, slug)
    }

    @TestFactory
    fun `a blocked store refuses`(): List<DynamicTest> {
        val stranger = openAccount()
        placeOrder().expectStatus().isCreated
        block()
        val routes = handlerMapping.handlerMethods.keys
            .flatMap { mapping -> mapping.methodsCondition.methods.flatMap { method -> mapping.patternValues.map { method.asHttpMethod() to it } } }
            .filter { (_, path) -> "/stores/{" in path && !path.startsWith("/admin") }
        assertTrue(routes.size >= 15) { "$routes" }

        return routes.flatMap { (method, pattern) ->
            val path = pattern.replace("{storeId}", store).replace("{slug}", slug).replace(Regex("""\{\w+}"""), "unknown")
            val isPublic = pattern.startsWith("/storefront") || (method == HttpMethod.POST && pattern.endsWith("/orders"))
            val expected = if (isPublic) mapOf(owner to 404, stranger to 404, null to 404) else mapOf(owner to 403, stranger to 404, null to 401)
            expected.map { (caller, status) ->
                val name = when (caller) {
                    owner -> "the owner"
                    null -> "someone without a session"
                    else -> "another account"
                }
                dynamicTest("$method $pattern to $name") {
                    val answer = if (method == HttpMethod.POST && pattern.endsWith("/images")) sendImage(store, caller) else send(method, path, caller, body = "{}")
                    assertEquals(status, answer.status())
                }
            }
        }
    }

    @Test
    fun `a blocked store sells nothing, and looks like one that does not exist`() {
        val code = placeOrder().json(expectedStatus = 201)["trackingCode"].asString()
        send(HttpMethod.GET, "/storefront/orders/$code", accessToken = null).expectStatus().isOk
        block()

        val unknown = parse("""{"status":404,"title":"Not Found","code":"NOT_FOUND"}""")
        assertEquals(unknown, placeOrder().json(expectedStatus = 404))
        assertEquals(unknown, send(HttpMethod.GET, "/storefront/stores/$slug", accessToken = null).json(expectedStatus = 404))
        assertEquals(unknown, send(HttpMethod.GET, "/storefront/stores/$store/menu", accessToken = null).json(expectedStatus = 404))
        assertEquals(unknown, send(HttpMethod.GET, "/storefront/orders/$code", accessToken = null).json(expectedStatus = 404))
        assertEquals(1, countOrders())
    }

    @Test
    fun `only the members know that the store is blocked`() {
        val stranger = openAccount()
        block()

        assertEquals(parse("""{"status":403,"title":"Forbidden","code":"STORE_BLOCKED"}"""), openQueue(owner).json(expectedStatus = 403))
        assertEquals("NOT_FOUND", openQueue(stranger).code(expectedStatus = 404))
    }

    @Test
    fun `an old link does not find a blocked store, and nobody else takes it`() {
        changeLink("$slug-b").expectStatus().isOk
        block()

        listOf(slug, "$slug-b").forEach { link ->
            send(HttpMethod.GET, "/storefront/stores/$link", accessToken = null).expectStatus().isNotFound
            assertEquals("SLUG_UNAVAILABLE", createStore(openAccount(), link).code(expectedStatus = 409))
        }
    }

    @Test
    fun `everything returns as it was`() {
        placeOrder().expectStatus().isCreated
        val before = snapshot()

        block()
        unblock().expectStatus().isNoContent

        assertEquals(before, snapshot())
        placeOrder().expectStatus().isCreated
    }

    @Test
    fun `the other stores of the account continue, and the blocked one stays in its list`() {
        val otherSlug = "$slug-other"
        val other = openStoreOf(owner, otherSlug)

        block()

        placeOrder(other).expectStatus().isCreated
        send(HttpMethod.GET, "/stores/$other/queue", owner).expectStatus().isOk
        assertEquals(setOf(store, other), storesOf(owner).map { it["id"].asString() }.toSet())
    }

    @Test
    fun `the open channel ends within five seconds, and does not open again`() {
        OrderStreamConsumer(baseUrl, UUID.fromString(store), lastEventId = "0", owner).use { consumer ->
            placeOrder().expectStatus().isCreated
            consumer.nextChange()

            block()

            assertTrue(consumer.awaitEnd(timeoutSeconds = 5))
        }
        val failure = assertThrows(IllegalStateException::class.java) {
            OrderStreamConsumer(baseUrl, UUID.fromString(store), lastEventId = "0", owner)
        }
        assertEquals("Status 403", failure.message)
    }

    @Test
    fun `a block and an unblock are recorded, with the reason`() {
        block(reason = "FRAUD")
        unblock().expectStatus().isNoContent

        val operations = operationsOn(store).reversed()

        assertEquals(listOf("BLOCK_STORE", "UNBLOCK_STORE"), operations.map { it["type"].asString() })
        assertEquals("FRAUD", operations.first()["reason"].asString())
        assertTrue(operations.last()["reason"].isNull)
    }

    @Test
    fun `repeating changes and records nothing`() {
        assertEquals("STORE_NOT_BLOCKED", unblock().code(expectedStatus = 409))

        val statuses = administrator.let { atTheSameTime(times = 4) { sendBlock().status() } }

        assertEquals(listOf(204, 409, 409, 409), statuses.sorted())
        assertEquals("STORE_ALREADY_BLOCKED", sendBlock().code(expectedStatus = 409))
        assertEquals(1, operationsOn(store).size)
    }

    @Test
    fun `an unknown link or reason blocks nothing`() {
        assertEquals("NOT_FOUND", sendBlock(link = "$slug-unknown").code(expectedStatus = 404))
        sendBlock(reason = "Marina did it").expectStatus().isBadRequest
        post("/admin/stores/$slug/block", "{}", administrator).expectStatus().isBadRequest

        assertFalse(findStore()["blocked"].asBoolean())
    }

    @Test
    fun `without the record the store is not blocked, and nobody is told`() {
        administrator.let { postgres.refusingRecords { sendBlock().expectStatus().is5xxServerError } }

        placeOrder().expectStatus().isCreated
        inbox.assertNoMoreThan(0, email)
    }

    @Test
    fun `a block that was undone tells nobody`() {
        assertThrows(IllegalStateException::class.java) {
            storeTransactions.inStore(StoreId(UUID.fromString(store))) {
                storeOperations.blockStore(ADMINISTRATOR_ID, slug, BlockReason.FRAUD)
                error("rollback")
            }
        }

        placeOrder().expectStatus().isCreated
        inbox.assertNoMoreThan(0, email)
    }

    @Test
    fun `the administrator finds the store by any of its links`() {
        changeLink("$slug-b").expectStatus().isOk
        block(reason = "OTHER")

        assertEquals(parse("""{"id":"$store","name":"Pastel da Feira","blocked":true}"""), findStore())
        send(HttpMethod.GET, "/admin/stores/$slug-unknown", administrator).expectStatus().isNotFound
    }

    @Test
    fun `the owner is told, without the reason and without the name of the store`() {
        block(reason = "FRAUD")
        val blocked = inbox.awaitEmails(email).single()
        unblock().expectStatus().isNoContent
        val unblocked = inbox.awaitEmails(email, count = 2).last()

        assertEquals("Uma loja da sua conta foi bloqueada no MenuLabs", blocked.subject)
        assertEquals("Uma loja da sua conta voltou a funcionar no MenuLabs", unblocked.subject)
        listOf(blocked, unblocked).flatMap { listOf(it.text, it.html) }.forEach { content ->
            assertEquals(emptyList<String>(), listOf("Pastel da Feira", slug, "FRAUD", "Marina").filter { it in content })
        }
    }

    @Test
    fun `an e-mail server that fails does not keep the store open`() {
        inbox.failFor(email, times = 3)

        block()

        placeOrder().expectStatus().isNotFound
    }

    private fun openStoreOf(accessToken: String, slug: String): String {
        val id = createStore(accessToken, slug).json(expectedStatus = 201)["id"].asString()
        StoreId(UUID.fromString(id)).let {
            sampleSettings.saveIfNeverChanged(it)
            sampleMenu.createIfMissing(it)
        }
        return id
    }

    private fun sendBlock(link: String = slug, reason: String = "FRAUD"): RestTestClient.ResponseSpec =
        post("/admin/stores/$link/block", """{"reason":"$reason"}""", administrator)

    private fun block(reason: String = "FRAUD") {
        sendBlock(reason = reason).expectStatus().isNoContent
    }

    private fun unblock(): RestTestClient.ResponseSpec = post("/admin/stores/$slug/unblock", "", administrator)

    private fun findStore(): JsonNode = send(HttpMethod.GET, "/admin/stores/$slug", administrator).json(expectedStatus = 200)

    private fun placeOrder(storeId: String = store): RestTestClient.ResponseSpec = post("/stores/$storeId/orders", ORDER)

    private fun openQueue(accessToken: String): RestTestClient.ResponseSpec = send(HttpMethod.GET, "/stores/$store/queue", accessToken)

    private fun changeLink(link: String) =
        send(HttpMethod.PUT, "/stores/$store/profile", owner, """{"version":1,"name":"Pastel da Feira","slug":"$link"}""")

    private fun snapshot(): List<JsonNode> =
        listOf("/stores/$store", "/stores/$store/menu", "/stores/$store/queue").map { send(HttpMethod.GET, it, owner).json(expectedStatus = 200) }

    private fun countOrders(): Int = postgres.countAsAdministrator("SELECT count(*) FROM orders.orders WHERE store_id = '$store'")
}

private fun PostgreSQLContainer.countAsAdministrator(query: String): Int =
    administratorDataSource().use { checkNotNull(JdbcTemplate(it).queryForObject(query, Int::class.java)) }
