package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import tools.jackson.databind.JsonNode

class PublicStoreTest : StoreSettingsTest() {

    @Test
    fun `anyone finds a store by its link, and sees only what the storefront shows`() {
        createStore(openAccount(), "$slug-other", name = "Sopa da Lua").expectStatus().isCreated
        saveHours(allWeek).expectStatus().isOk
        saveFulfillment(fulfillment(byNeighborhood(area("a", "Centro", 400)), pickupEnabled = true, minimumOrder = 2000)).expectStatus().isOk
        val saved = change("payment", """{"version":1,"payment":{"methods":["CASH"],"pix":null}}""").json(expectedStatus = 200)

        val shown = listOf("id", "profile", "availability", "hours", "fulfillment").joinToString { """"$it":${saved[it]}""" }
        assertEquals(parse("""{$shown,"paymentMethods":["CASH"]}"""), find(slug))
    }

    @Test
    fun `the address of a store without pickup is only for the owner`() {
        val saved = saveFulfillment(fulfillment("""{"mode":"FIXED","fee":500}""", pickupEnabled = false)).json(expectedStatus = 200)

        assertEquals(parse(ADDRESS), saved["fulfillment"]["address"])
        assertEquals(parse(fulfillment("""{"mode":"FIXED","fee":500}""", pickupEnabled = false, address = null)), find(slug)["fulfillment"])
    }

    @Test
    fun `every link that the store had leads to it, with the current one`() {
        listOf("$slug-b", "$slug-c").forEachIndexed { index, link ->
            send(HttpMethod.PUT, "/stores/${store.id}/profile", owner, """{"version":${index + 1},"name":"Pastel da Feira","slug":"$link"}""").expectStatus().isOk
        }

        val found = listOf(slug, "$slug-b", "$slug-c").map(::find)

        assertEquals(listOf(store.id), found.map { it["id"].asString() }.distinct())
        assertEquals(listOf("$slug-c"), found.map { it["profile"]["slug"].asString() }.distinct())
    }

    @Test
    fun `a link that no store has is not found`() {
        listOf("$slug-x", "images", "Not-A-Link").forEach { link ->
            assertEquals("NOT_FOUND", send(HttpMethod.GET, "/storefront/stores/$link", accessToken = null).code(expectedStatus = 404))
        }
    }

    private fun find(link: String): JsonNode = send(HttpMethod.GET, "/storefront/stores/$link", accessToken = null).json(expectedStatus = 200)
}
