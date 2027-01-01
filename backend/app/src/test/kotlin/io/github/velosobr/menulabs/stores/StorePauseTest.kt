package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

class StorePauseTest : StoreSettingsTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `a pause closes the store until it resumes`() {
        val open = saveHours(allWeek).json(expectedStatus = 200)

        val paused = pause().json(expectedStatus = 200)

        assertEquals(true, paused["paused"].asBoolean())
        assertEquals(parse("""{"open":false,"reason":"STORE_PAUSED","nextOpening":null}"""), paused["availability"])
        assertEquals(paused, current())
        assertEquals(open, pause(false).json(expectedStatus = 200))
    }

    @Test
    fun `resuming does not open a store out of its hours`() {
        pause().expectStatus().isOk

        assertEquals("STORE_CLOSED", pause(false).json(expectedStatus = 200)["availability"]["reason"].asString())
    }

    @Test
    fun `repeating a pause is harmless`() {
        val first = pause().json(expectedStatus = 200)

        assertEquals(first, pause().json(expectedStatus = 200))
    }

    @Test
    fun `a pause in the middle of the edits refuses none of them, and stays`() {
        pause().expectStatus().isOk

        saveHours(allWeek).expectStatus().isOk
        saveFulfillment(fulfillment("""{"mode":"FIXED","fee":500}""")).expectStatus().isOk
        saveName("Sopa da Lua").expectStatus().isOk

        val saved = current()
        assertEquals("STORE_PAUSED", saved["availability"]["reason"].asString())
        assertEquals(parse(allWeek), saved["hours"])
        assertEquals(500, saved["fulfillment"]["delivery"]["fee"].asInt())
        assertEquals("Sopa da Lua", saved["profile"]["name"].asString())
    }

    @Test
    fun `a pause and an edit at the same time are both kept`() {
        repeat(5) { round ->
            pause(false).expectStatus().isOk

            val answers = atTheSameTime(2) { if (it == 0) pause().status() else saveHours("[${interval("MONDAY", "10:0$round", "11:00")}]", version = round + 1).status() }

            assertEquals(listOf(200, 200), answers)
            assertEquals(true, current()["paused"].asBoolean())
            assertEquals("10:0$round", current()["hours"][0]["opens"].asString())
        }
    }

    @Test
    fun `a pause does not wait for an edit of the brand`() {
        val storeId = UUID.fromString(store.id)

        storeTransactions.inStore(StoreId(storeId)) {
            jdbcClient.sql("SELECT 1 FROM stores.profiles WHERE store_id = ? FOR UPDATE").param(storeId).query(Int::class.java).single()

            assertEquals(200, CompletableFuture.supplyAsync { pause().status() }.get(5, TimeUnit.SECONDS))
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["{}", """{"paused":null}""", """{"pause":false}""", """{"paused":"later"}"""])
    fun `a request that does not say the state changes nothing`(body: String) {
        val paused = pause().json(expectedStatus = 200)

        change("pause", body).expectStatus().isBadRequest

        assertEquals(paused, current())
    }

    @Test
    fun `the store of someone else is out of reach`() {
        val other = openAccount()

        listOf("hours" to """{"version":1,"hours":$allWeek}""", "pause" to """{"paused":true}""").forEach { (setting, body) ->
            assertEquals("NOT_FOUND", change(setting, body, accessToken = other).code(expectedStatus = 404))
            assertEquals("UNAUTHORIZED", change(setting, body, accessToken = null).code(expectedStatus = 401))
        }

        assertEquals(store, current())
    }
}
