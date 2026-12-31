package io.github.velosobr.menulabs.app.journey

import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put

data class ConfirmedOrder(val number: Int, val sentAt: Instant)

private const val LONGEST_ANSWER_SECONDS = 30L

/** Someone who orders on the pages of the storefront, in Chrome. */
class Customer(siteUrl: String) : AutoCloseable {

    private val process = ProcessBuilder("node", "customer.mjs")
        .directory(File(System.getProperty("menulabs.storefront")))
        .redirectError(ProcessBuilder.Redirect.INHERIT)
        .apply { environment()["MENULABS_BFF_URL"] = siteUrl }
        .start()
    private val input = process.outputStream.bufferedWriter()
    private val output = process.inputStream.bufferedReader()

    init {
        answer().get()
    }

    fun placeOrder(store: String, name: String): CompletableFuture<ConfirmedOrder> {
        val order = buildJsonObject {
            put("store", store)
            put("name", name)
        }
        input.write("$order\n")
        input.flush()
        return answer().thenApply {
            ConfirmedOrder(
                number = it.getValue("number").jsonPrimitive.int,
                sentAt = Instant.fromEpochMilliseconds(it.getValue("sentAt").jsonPrimitive.long),
            )
        }
    }

    override fun close() {
        process.outputStream.close()
        if (!process.waitFor(10, TimeUnit.SECONDS)) process.destroyForcibly()
    }

    private fun answer(): CompletableFuture<JsonObject> = CompletableFuture
        .supplyAsync { Json.parseToJsonElement(checkNotNull(output.readLine()) { "Chrome stopped" }).jsonObject }
        .orTimeout(LONGEST_ANSWER_SECONDS, TimeUnit.SECONDS)
}
