package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.accounts.PASSWORD
import io.github.velosobr.menulabs.accounts.StoreMemberRepository
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.administratorDataSource
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.ownerDataSource
import io.github.velosobr.menulabs.shared.PaymentMethod
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpMethod
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.util.UUID

private const val CPF = "12345678909"
private const val TYPED_CPF = "123.456.789-09"
private const val FIRST_RANDOM = "123e4567-e12b-12d1-a456-426655440000"
private const val RECEIVER = "Zeferina Quitutes"
private const val CITY = "Jabuticabal"

@ActiveProfiles("local")
class StorePaymentTest : StoreSettingsTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var storeSettingsEditor: StoreSettingsEditor

    @Autowired
    private lateinit var storeSettingsRepository: StoreSettingsRepository

    @Autowired
    private lateinit var pixChangeRepository: PixChangeRepository

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `a new store has no method, no account and no record`() {
        assertEquals(parse("""{"methods":[],"pix":null}"""), store["payment"])
        assertEquals(1, store["paymentVersion"].asInt())
        assertEquals(emptyList<JsonNode>(), changes())
    }

    @Test
    fun `cash and card are saved with an old password, and leave the other versions`() {
        val saved = savePayment(payment("CASH", "CARD"), token = tokenWithOldPassword()).json(expectedStatus = 200)

        assertEquals(parse("""{"methods":["CASH","CARD"],"pix":null}"""), saved["payment"])
        assertEquals(2, saved["paymentVersion"].asInt())
        listOf("profileVersion", "hoursVersion", "fulfillmentVersion").forEach { assertEquals(store[it], saved[it]) }
        assertEquals(emptyList<JsonNode>(), changes())
    }

    @Test
    fun `the methods come back in the same order, whatever the order sent`() {
        val saved = savePayment(payment("CARD", "CASH", "PIX", pix = account())).json(expectedStatus = 200)

        assertEquals(parse("""["PIX","CASH","CARD"]"""), saved["payment"]["methods"])
    }

    @Test
    fun `the key is normalized, and the receiver and the city stay as typed`() {
        val saved = savePayment(payment("PIX", pix = account(TYPED_CPF, "Açaí da Praça", "São Paulo"))).json(expectedStatus = 200)

        assertEquals(parse(account(CPF, "Açaí da Praça", "São Paulo")), saved["payment"]["pix"])
        assertEquals(saved, current())
    }

    @Test
    fun `at least one method is needed`() {
        assertRefused(savePayment(payment()), "payment.methods")
    }

    @Test
    fun `Pix needs an account`() {
        assertRefused(savePayment(payment("PIX")), "payment.pix")
    }

    @Test
    fun `an account with a wrong field is refused with its path`() {
        assertRefused(savePayment(payment("PIX", pix = account(key = "12345678900"))), "payment.pix.key")
        listOf("a".repeat(26), "   ", "Pastel 🥟").forEach {
            assertRefused(savePayment(payment("PIX", pix = account(receiverName = it))), "payment.pix.receiverName")
        }
        assertRefused(savePayment(payment("PIX", pix = account(receiverCity = "Pindamonhangabas"))), "payment.pix.receiverCity")
        assertRefused(
            savePayment(payment("PIX", pix = account("minha chave", "a".repeat(26), "a".repeat(16)))),
            "payment.pix.key",
            "payment.pix.receiverName",
            "payment.pix.receiverCity",
        )
    }

    @Test
    fun `the receiver has up to 25 letters and the city up to 15, without counting the accents`() {
        savePayment(payment("PIX", pix = account(receiverName = "a".repeat(25), receiverCity = "a".repeat(15)))).expectStatus().isOk
        savePayment(payment("PIX", pix = account(receiverName = "á".repeat(25), receiverCity = "é".repeat(15))), version = 2).expectStatus().isOk
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            """{"version":1,"payment":{"methods":["CHEQUE"],"pix":null}}""",
            """{"version":1,"payment":{"methods":[null],"pix":null}}""",
            """{"version":1,"payment":{"methods":null,"pix":null}}""",
            """{"payment":{"methods":["CASH"],"pix":null}}""",
            """{"version":0,"payment":{"methods":["CASH"],"pix":null}}""",
            """{"version":1}""",
            """{"version":1,"payment":{"methods":["CASH"],"pix":{"receiverName":"Pastel","receiverCity":"Centro"}}}""",
            """{"version":1,"payment":{"methods":["CASH"],"pix":{"key":null,"receiverName":"Pastel","receiverCity":"Centro"}}}""",
        ],
    )
    fun `a malformed body changes nothing`(body: String) {
        change("payment", body).expectStatus().isBadRequest

        assertEquals(store, current())
    }

    @Test
    fun `every change of the account needs a recent password`() {
        val old = tokenWithOldPassword()
        assertNeedsPassword(payment("PIX", pix = account()), version = 1, token = old)
        savePayment(payment("PIX", "CASH", pix = account())).expectStatus().isOk

        listOf(
            payment("PIX", "CASH", pix = account(key = FIRST_RANDOM)),
            payment("PIX", "CASH", pix = account(receiverName = "Outro Nome")),
            payment("PIX", "CASH", pix = account(receiverCity = "Outra Cidade")),
            payment("CASH"),
        ).forEach { assertNeedsPassword(it, version = 2, token = old) }

        val confirmed = post("/auth/reauthentication", """{"password":"$PASSWORD"}""", old).json(expectedStatus = 200).accessToken
        savePayment(payment("CASH"), version = 2, token = confirmed).expectStatus().isOk
    }

    @Test
    fun `changing only the methods needs no password and leaves no record`() {
        savePayment(payment("PIX", pix = account())).expectStatus().isOk
        val old = tokenWithOldPassword()
        val record = changes()

        savePayment(payment("PIX", "CARD", pix = account(key = TYPED_CPF)), version = 2, token = old).expectStatus().isOk
        savePayment(payment("CARD", pix = account()), version = 3, token = old).expectStatus().isOk
        savePayment(payment("PIX", pix = account()), version = 4, token = old).expectStatus().isOk

        assertEquals(record, changes())
    }

    @Test
    fun `turning Pix off keeps the account`() {
        savePayment(payment("PIX", "CASH", pix = account())).expectStatus().isOk

        val saved = savePayment(payment("CASH", pix = account()), version = 2).json(expectedStatus = 200)

        assertEquals(parse(account()), saved["payment"]["pix"])
        assertEquals(parse("""["CASH"]"""), publicStore()["paymentMethods"])
    }

    @Test
    fun `the record keeps who changed the account and only a part of each key`() {
        savePayment(payment("PIX", pix = account())).expectStatus().isOk
        savePayment(payment("PIX", pix = account(key = FIRST_RANDOM)), version = 2).expectStatus().isOk
        savePayment(payment("PIX", pix = account(key = FIRST_RANDOM, receiverName = "Outro Nome")), version = 3).expectStatus().isOk
        savePayment(payment("CASH"), version = 4).expectStatus().isOk

        val cpf = """{"type":"CPF","hint":"***.456.789-**"}"""
        val random = """{"type":"RANDOM","hint":"********0000"}"""
        val expected = listOf(
            Triple(random, "null", true),
            Triple(random, random, false),
            Triple(cpf, random, true),
            Triple("null", cpf, true),
        )
        val changes = changes()
        assertEquals(
            expected.mapIndexed { index, (previous, key, changed) ->
                parse("""{"at":${changes[index]["at"]},"actorName":"Marina Teste","previousKey":$previous,"key":$key,"keyChanged":$changed}""")
            },
            changes,
        )
        val rows = postgres.administratorDataSource().use {
            JdbcTemplate(it).queryForList(
                "SELECT row_to_json(c)::text FROM stores.pix_changes c WHERE store_id = '${store.id}'",
                String::class.java,
            )
        }
        assertEquals(4, rows.size)
        val answer = send(HttpMethod.GET, "/stores/${store.id}/pix-changes", owner).expectStatus().isOk
            .expectBody(String::class.java).returnResult().responseBody.orEmpty()
        assertEquals(emptyList<String>(), listOf(CPF, FIRST_RANDOM, RECEIVER, CITY, "Outro Nome").filter { it in answer || it in "$rows" })
    }

    @Test
    fun `the record stays after the account is deleted, without the name`() {
        savePayment(payment("PIX", pix = account())).expectStatus().isOk
        val deleted = accountIdOf(owner)
        val other = openAccount()
        storeMemberRepository.insertOwner(UserId(accountIdOf(other)), StoreId(UUID.fromString(store.id)))

        postgres.ownerDataSource().use { JdbcTemplate(it).update("DELETE FROM accounts.users WHERE id = ?", deleted) }

        assertTrue(changes(token = other).single()["actorName"].isNull)
    }

    @Test
    fun `an edit of another version is a conflict, also with an old password`() {
        val first = savePayment(payment("PIX", pix = account())).json(expectedStatus = 200)

        listOf(1, 3).forEach { version ->
            assertEquals("EDIT_CONFLICT", savePayment(payment("CASH"), version).code(expectedStatus = 409))
        }
        val old = tokenWithOldPassword()
        assertEquals("EDIT_CONFLICT", savePayment(payment("CASH"), version = 1, token = old).code(expectedStatus = 409))

        assertEquals(first, current())
        assertEquals(1, changes().size)
    }

    @Test
    fun `of the edits sent at the same time only one is accepted and recorded`() {
        repeat(5) { round ->
            val token = openAccount()
            val storeId = createStore(token, "$slug-$round").json(expectedStatus = 201).id
            val keys = List(8) { "${UUID.randomUUID()}" }

            val statuses = atTheSameTime(times = 8) { savePayment(payment("PIX", pix = account(key = keys[it])), storeId = storeId, token = token).status() }

            assertEquals(listOf(200) + List(7) { 409 }, statuses.sorted())
            val saved = getStore(storeId, token).json(expectedStatus = 200)
            assertEquals(keys[statuses.indexOf(200)], saved["payment"]["pix"]["key"].asString())
            assertEquals(1, changes(storeId, token).size)
        }
    }

    @Test
    fun `only the members of the store read or change the payment`() {
        val saved = savePayment(payment("PIX", pix = account())).json(expectedStatus = 200)
        val record = changes()
        val stranger = openAccount()

        listOf(stranger to 404, null to 401).forEach { (token, status) ->
            assertEquals(status, savePayment(payment("CASH"), version = 2, token = token).status())
            assertEquals(status, send(HttpMethod.GET, "/stores/${store.id}/pix-changes", token).status())
        }

        assertEquals(saved, current())
        assertEquals(record, changes())
    }

    @Test
    fun `the key of one store of an account does not change the other`() {
        savePayment(payment("PIX", pix = account())).expectStatus().isOk
        val otherId = createStore(owner, "$slug-other").json(expectedStatus = 201).id
        val other = savePayment(payment("PIX", pix = account()), storeId = otherId).json(expectedStatus = 200)
        val record = changes(otherId)

        savePayment(payment("PIX", pix = account(key = FIRST_RANDOM)), version = 2).expectStatus().isOk

        assertEquals(other, getStore(otherId, owner).json(expectedStatus = 200))
        assertEquals(record, changes(otherId))
    }

    @Test
    fun `a change that is undone leaves neither the key nor the record`() {
        val storeId = StoreId(UUID.fromString(store.id))
        val token = Jwt.withTokenValue("token").header("alg", "HS256").claim("auth_time", Instant.now()).build()
        val payment = PaymentSettings(setOf(PaymentMethod.PIX), PixAccount(PixKey(PixKeyType.CPF, CPF), RECEIVER, CITY))
        SecurityContextHolder.getContext().authentication = JwtAuthenticationToken(token)
        try {
            val failure = assertThrows(IllegalStateException::class.java) {
                storeTransactions.inStore(storeId) {
                    storeSettingsEditor.changePayment(storeId, 1, payment, accountIdOf(owner))
                    assertEquals(2, storeSettingsRepository.findSettings(storeId).paymentVersion)
                    assertEquals(1, pixChangeRepository.findLatestChanges(storeId).size)
                    error("rollback")
                }
            }
            assertEquals("rollback", failure.message)
        } finally {
            SecurityContextHolder.clearContext()
        }

        assertEquals(store, current())
        assertEquals(emptyList<JsonNode>(), changes())
    }

    @ParameterizedTest
    @ValueSource(strings = ["UPDATE stores.pix_changes SET key_changed = false", "DELETE FROM stores.pix_changes"])
    fun `the application cannot change the record`(attack: String) {
        savePayment(payment("PIX", pix = account())).expectStatus().isOk

        val refused = assertThrows(DataAccessException::class.java) {
            storeTransactions.inStore(StoreId(UUID.fromString(store.id))) { jdbcClient.sql(attack).update() }
        }

        assertTrue("permission denied" in refused.message.orEmpty()) { "$refused" }
    }

    @Test
    fun `the public store shows the methods and nothing of the account`() {
        savePayment(payment("PIX", "CARD", pix = account(key = FIRST_RANDOM))).expectStatus().isOk

        val answer = send(HttpMethod.GET, "/storefront/stores/$slug", accessToken = null).expectStatus().isOk
            .expectBody(String::class.java).returnResult().responseBody.orEmpty()

        assertEquals(parse("""["PIX","CARD"]"""), parse(answer)["paymentMethods"])
        assertEquals(emptyList<String>(), listOf(FIRST_RANDOM, RECEIVER, CITY).filter { it in answer })
    }

    private fun account(key: String = CPF, receiverName: String = RECEIVER, receiverCity: String = CITY) =
        """{"key":"$key","receiverName":"$receiverName","receiverCity":"$receiverCity"}"""

    private fun payment(vararg methods: String, pix: String? = null) =
        """{"methods":[${methods.joinToString { "\"$it\"" }}],"pix":$pix}"""

    private fun savePayment(payment: String, version: Int = 1, storeId: String = store.id, token: String? = owner) =
        change("payment", """{"version":$version,"payment":$payment}""", storeId, token)

    private fun changes(storeId: String = store.id, token: String = owner): List<JsonNode> =
        send(HttpMethod.GET, "/stores/$storeId/pix-changes", token).json(expectedStatus = 200)["changes"].values().toList()

    private fun publicStore(): JsonNode = send(HttpMethod.GET, "/storefront/stores/$slug", accessToken = null).json(expectedStatus = 200)

    private fun tokenWithOldPassword(): String {
        val email = getAccount(owner).json(expectedStatus = 200)["email"].asString()
        return sessionWithOldPassword(signIn(email).json(expectedStatus = 200)).accessToken
    }

    private fun assertNeedsPassword(payment: String, version: Int, token: String) {
        val before = current() to changes()

        assertEquals("REAUTHENTICATION_REQUIRED", savePayment(payment, version, token = token).code(expectedStatus = 403))

        assertEquals(before, current() to changes())
    }
}
