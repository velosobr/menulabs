package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.springframework.http.HttpMethod
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.time.DayOfWeek

abstract class StoreSettingsTest : StoresTest() {

    protected lateinit var owner: String
    protected lateinit var store: JsonNode

    @BeforeEach
    fun openStore() {
        owner = openAccount()
        store = createStore(owner).json(expectedStatus = 201)
    }

    protected fun current(): JsonNode = getStore(store.id, owner).json(expectedStatus = 200)

    protected fun change(setting: String, body: String, storeId: String = store.id, accessToken: String? = owner): RestTestClient.ResponseSpec =
        send(HttpMethod.PUT, "/stores/$storeId/$setting", accessToken, body)

    protected fun saveHours(hours: String, version: Int = 1) = change("hours", """{"version":$version,"hours":$hours}""")

    protected fun saveFulfillment(fulfillment: String, version: Int = 1) =
        change("fulfillment", """{"version":$version,"fulfillment":$fulfillment}""")

    protected fun pause(paused: Boolean = true) = change("pause", """{"paused":$paused}""")

    protected fun saveName(name: String, version: Int = 1) = change("profile", """{"version":$version,"name":"$name","slug":"$slug"}""")

    protected fun assertRefused(answer: RestTestClient.ResponseSpec, vararg paths: String) {
        val problem = answer.json(expectedStatus = 400)
        val expected = paths.joinToString { """{"code":"INVALID_FIELD","path":"$it"}""" }
        assertEquals(
            parse("""{"status":400,"title":"Bad Request","code":"VALIDATION_FAILED","errors":[$expected]}"""),
            problem,
        )
        assertEquals(store, current())
    }
}

fun interval(day: String, opens: String, closes: String) = """{"day":"$day","opens":"$opens","closes":"$closes"}"""

val allWeek = DayOfWeek.entries.joinToString(prefix = "[", postfix = "]") { interval(it.name, "00:00", "00:00") }

const val ADDRESS = """{"street":"Rua das Palmeiras","number":"100","neighborhood":"Centro","city":"Cidade Exemplo","state":"SP"}"""

fun area(id: String, name: String, fee: Long) = """{"id":"$id","name":"$name","fee":$fee}"""

fun byNeighborhood(vararg areas: String) = """{"mode":"BY_NEIGHBORHOOD","areas":[${areas.joinToString()}]}"""

fun fulfillment(delivery: String? = null, pickupEnabled: Boolean = false, minimumOrder: Long = 0, address: String? = ADDRESS) =
    """{"delivery":$delivery,"pickupEnabled":$pickupEnabled,"minimumOrder":$minimumOrder,"address":$address}"""
