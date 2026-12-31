package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import tools.jackson.databind.JsonNode

class PublicStoreTest : StoresTest() {

    @Test
    fun `anyone finds a store by its link, and sees only what the storefront shows`() {
        val store = createStore(openAccount()).json(expectedStatus = 201)
        createStore(openAccount(), "$slug-other", name = "Sopa da Lua").expectStatus().isCreated

        val found = find(slug)

        assertEquals(parse("""{"id":${store["id"]},"profile":${store["profile"]}}"""), found)
    }

    @Test
    fun `every link that the store had leads to it, with the current one`() {
        val owner = openAccount()
        val storeId = createStore(owner).json(expectedStatus = 201)["id"].asString()
        listOf("$slug-b", "$slug-c").forEachIndexed { index, link ->
            send(HttpMethod.PUT, "/stores/$storeId/profile", owner, """{"version":${index + 1},"name":"Pastel da Feira","slug":"$link"}""").expectStatus().isOk
        }

        val found = listOf(slug, "$slug-b", "$slug-c").map(::find)

        assertEquals(listOf(storeId), found.map { it["id"].asString() }.distinct())
        assertEquals(listOf("$slug-c"), found.map { it["profile"]["slug"].asString() }.distinct())
    }

    @Test
    fun `a link that no store has is not found`() {
        listOf(slug, "images", "Not-A-Link").forEach { link ->
            assertEquals("NOT_FOUND", send(HttpMethod.GET, "/storefront/stores/$link", accessToken = null).code(expectedStatus = 404))
        }
    }

    private fun find(link: String): JsonNode = send(HttpMethod.GET, "/storefront/stores/$link", accessToken = null).json(expectedStatus = 200)
}
