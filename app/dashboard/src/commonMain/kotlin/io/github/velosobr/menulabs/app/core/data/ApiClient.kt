package io.github.velosobr.menulabs.app.core.data

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS = 10_000L
private val defaultRetry = 1.seconds
private val longestRetry = 10.seconds

private val temporaryStatuses =
    setOf(HttpStatusCode.BadGateway, HttpStatusCode.ServiceUnavailable, HttpStatusCode.GatewayTimeout)

internal val apiJson = Json { ignoreUnknownKeys = true }

internal fun createApiClient(apiUrl: String, clientVersion: String, engine: HttpClientEngine) = HttpClient(engine) {
    install(HttpRequestRetry) {
        maxRetries = 1
        retryIf { request, response ->
            request.method == HttpMethod.Get &&
                response.status in temporaryStatuses &&
                (response.retryAfter() ?: defaultRetry) <= longestRetry
        }
        retryOnExceptionIf { request, cause -> request.method == HttpMethod.Get && cause.unwrapCancellationException() is IOException }
        delayMillis(respectRetryAfterHeader = false) { (response?.retryAfter() ?: defaultRetry).inWholeMilliseconds }
    }
    install(HttpTimeout) { requestTimeoutMillis = TIMEOUT_MILLIS }
    defaultRequest {
        url("$apiUrl/")
        header("Client-Version", clientVersion)
    }
}

internal suspend inline fun <reified T> HttpClient.requestJson(
    path: String,
    configure: HttpRequestBuilder.() -> Unit = {},
): ApiResult<T> {
    val response: HttpResponse
    val body: String
    try {
        response = request(path, configure)
        body = response.bodyAsText()
    } catch (_: IOException) {
        return ApiResult.Failure(ApiError.NETWORK)
    }
    if (!response.status.isSuccess()) return ApiResult.Failure(apiErrorOf(response.status, body))

    return try {
        ApiResult.Success(apiJson.decodeFromString<T>(body))
    } catch (_: SerializationException) {
        ApiResult.Failure(ApiError.INVALID_RESPONSE)
    }
}

internal fun apiErrorOf(status: HttpStatusCode, body: String): ApiError {
    val problem = try {
        apiJson.decodeFromString<ProblemDto>(body)
    } catch (_: SerializationException) {
        return if (status in temporaryStatuses) ApiError.SERVICE_UNAVAILABLE else ApiError.UNKNOWN
    }
    return problem.code.toEnumOr(ApiError.UNKNOWN)
}

internal fun HttpResponse.retryAfter(): Duration? = headers[HttpHeaders.RetryAfter]?.toLongOrNull()?.seconds
