package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import tools.jackson.databind.JsonNode
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class RegistrationTest : AccountsTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Test
    fun `a new account is already signed in and has no store`() {
        val session = register().json(expectedStatus = 201)

        assertEquals(900, session["expiresInSeconds"].asInt())
        val account = getAccount(session.accessToken).json(expectedStatus = 200)
        assertEquals("Marina Teste", account["name"].asString())
        assertEquals(email, account["email"].asString())
        assertTrue(account["stores"].isEmpty)
    }

    @Test
    fun `an account sees its own stores and no other`() {
        val (stores, otherStore) = List(2) { UUID.randomUUID() }.sorted() to UUID.randomUUID()
        val session = openSession()
        val userId = accountId(session.accessToken)
        val otherUser = accountId(register(email = "other-$email").json(expectedStatus = 201).accessToken)
        stores.forEach { storeMemberRepository.insertOwner(UserId(userId), StoreId(it)) }
        storeMemberRepository.insertOwner(UserId(otherUser), StoreId(otherStore))

        val account = getAccount(session.accessToken).json(expectedStatus = 200)

        assertEquals(stores.map { "$it OWNER" }.toSet(), account["stores"].values().map { "${it["id"].asString()} ${it["role"].asString()}" }.toSet())
    }

    @Test
    fun `an e-mail in use is refused, whatever the case, and keeps its password`() {
        openSession()

        val problem = register(email = email.uppercase(), password = "another password").json(expectedStatus = 409)

        assertEquals("EMAIL_UNAVAILABLE", problem["code"].asString())
        signIn().expectStatus().isOk
        signIn(password = "another password").expectStatus().isEqualTo(422)
    }

    @Test
    fun `simultaneous registrations create one account`() {
        val statuses = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(4) { executor.submit(Callable { register().returnResult(String::class.java).status.value() }) }.map { it.get() }
        }

        assertEquals(listOf(201, 409, 409, 409), statuses.sorted())
    }

    @ParameterizedTest
    @ValueSource(strings = ["12345678", "Senha123", "aaaaaaaa"])
    fun `a common password is refused`(password: String) {
        assertTooCommon(register(password = password).json(expectedStatus = 400))
    }

    @Test
    fun `the e-mail as password is refused`() {
        assertTooCommon(register(password = email.uppercase()).json(expectedStatus = 400))
    }

    @ParameterizedTest
    @CsvSource(
        "'', dona@example.com, pastel de queijo, name",
        "Marina, not-an-email, pastel de queijo, email",
        "Marina, dona@example.com, curta12, password",
    )
    fun `an invalid field is refused without repeating it`(name: String, email: String, password: String, field: String) {
        val problem = register(email, password, name).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"$field"}]"""), problem["errors"])
        assertFalse(problem.toString().contains(password))
    }

    @Test
    fun `accounts with the same password have different hashes, without the password`() {
        openSession()
        register(email = "other-$email").expectStatus().isCreated

        val (first, second) = jdbcClient.sql("SELECT password_hash FROM accounts.users WHERE email IN (?, ?)")
            .params(email, "other-$email")
            .query(String::class.java)
            .list()
            .filterNotNull()

        assertNotEquals(first, second)
        assertTrue(first.startsWith("\$argon2id\$v=19\$m=19456,t=2,p=1\$")) { first }
    }

    private fun accountId(accessToken: String): UUID =
        UUID.fromString(getAccount(accessToken).json(expectedStatus = 200)["id"].asString())

    private fun assertTooCommon(problem: JsonNode) {
        assertEquals("VALIDATION_FAILED", problem["code"].asString())
        assertEquals(parse("""[{"code":"PASSWORD_TOO_COMMON","path":"password"}]"""), problem["errors"])
    }
}
