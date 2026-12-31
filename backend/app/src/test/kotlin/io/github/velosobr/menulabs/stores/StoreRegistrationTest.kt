package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.util.UUID

class StoreRegistrationTest : StoresTest() {

    @Test
    fun `an account creates a store and becomes its owner`() {
        val owner = openAccount()

        val created = createStore(owner, name = "  Pastel da Feira ").json(expectedStatus = 201)

        assertEquals(
            parse(
                """
                {"name":"Pastel da Feira","slug":"$slug","url":"https://menulabs.example/$slug","currency":"BRL","timeZone":"America/Sao_Paulo",
                 "brandColor":null,"logo":null,"cover":null,"whatsappPhone":null}
                """,
            ),
            created["profile"],
        )
        assertEquals(1, created["profileVersion"].asInt())
        assertEquals(created, getStore(created["id"].asString(), owner).json(expectedStatus = 200))
        assertEquals(parse("""[{"id":${created["id"]},"name":"Pastel da Feira","role":"OWNER"}]"""), getAccount(owner).json(expectedStatus = 200)["stores"])
    }

    @Test
    fun `without a session nothing is created`() {
        assertEquals("UNAUTHORIZED", createStore(accessToken = null).code(expectedStatus = 401))

        createStore(openAccount()).expectStatus().isCreated
    }

    @ParameterizedTest
    @CsvSource(
        "'', pastel-da-feira, name",
        "'   ', pastel-da-feira, name",
        "Um nome de loja comprido demais para caber no topo do site dela, pastel-da-feira, name",
        "Pastel, ab, slug",
        "Pastel, um-link-comprido-demais-para-caber-aqui-x, slug",
        "Pastel, Pastel-da-Feira, slug",
        "Pastel, pastel--da-feira, slug",
        "Pastel, -pastel, slug",
        "Pastel, pastel/da/feira, slug",
        "Pastel, pastél, slug",
    )
    fun `an invalid field is refused`(name: String, slug: String, field: String) {
        val problem = createStore(openAccount(), slug, name).json(expectedStatus = 400)

        assertEquals("VALIDATION_FAILED", problem["code"].asString())
        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"$field"}]"""), problem["errors"])
    }

    @Test
    fun `a link in use is refused, and the account stays without a store`() {
        createStore(openAccount()).expectStatus().isCreated
        val other = openAccount()

        assertEquals("SLUG_UNAVAILABLE", createStore(other).code(expectedStatus = 409))

        assertEquals(emptyList<Any>(), storesOf(other))
    }

    @ParameterizedTest
    @ValueSource(strings = ["images", "api", "assets", "actuator", "error", "admin", "menulabs", "menulabs-suporte"])
    fun `a reserved link is refused like one in use`(slug: String) {
        assertEquals("SLUG_UNAVAILABLE", createStore(openAccount(), slug).code(expectedStatus = 409))
    }

    @Test
    fun `simultaneous accounts with the same link create one store`() {
        val accounts = List(8) { openAccount() }

        val statuses = atTheSameTime(accounts.size) { createStore(accounts[it]).status() }

        assertEquals(listOf(201) + List(7) { 409 }, statuses.sorted())
        assertEquals(1, accounts.sumOf { storesOf(it).size })
    }

    @Test
    fun `an account has up to five stores, even when it creates them at the same time`() {
        val owner = openAccount()
        val slugs = List(8) { "$slug-$it" }

        val statuses = atTheSameTime(slugs.size) { createStore(owner, slugs[it]).status() }

        assertEquals(List(5) { 201 } + List(3) { 422 }, statuses.sorted())
        assertEquals(5, storesOf(owner).size)
        assertEquals("STORE_LIMIT_REACHED", createStore(owner).code(expectedStatus = 422))
        createStore(openAccount(), slugs[statuses.indexOf(422)]).expectStatus().isCreated
    }

    @Test
    fun `the store of another account looks like one that does not exist`() {
        val storeId = createStore(openAccount()).json(expectedStatus = 201)["id"].asString()
        val other = openAccount()

        val (existing, unknown) = listOf(storeId, "${UUID.randomUUID()}").map { getStore(it, other).json(expectedStatus = 404) }

        assertEquals(unknown, existing)
    }
}
