package io.github.velosobr.menulabs.app

import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

val apiContract = File(System.getProperty("menulabs.api-contract"))

fun contractExample(name: String): JsonElement =
    Json.parseToJsonElement(apiContract.resolve("examples/$name.json").readText()).jsonObject.getValue("value")

fun MockRequestHandleScope.respondJson(
    body: JsonElement,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(body.toString(), status, headersOf("Content-Type", "application/json"))
