package io.github.velosobr.menulabs.app.core.data.session

import io.github.velosobr.menulabs.app.core.data.apiJson
import io.github.velosobr.menulabs.app.core.data.requestJson
import io.github.velosobr.menulabs.app.core.data.requestText
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.map
import io.github.velosobr.menulabs.app.core.domain.session.IssuedTokens
import io.github.velosobr.menulabs.app.core.domain.session.SessionApi
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent

private const val DELIVERY_IN_THE_BODY = "BODY"

internal class KtorSessionApi(private val client: HttpClient) : SessionApi {

    override suspend fun signIn(email: String, password: String): ApiResult<IssuedTokens> =
        client.requestJson<SessionDto>("auth/sessions") { post(SignInRequestDto(email, password, DELIVERY_IN_THE_BODY)) }.map { it.toDomain() }

    override suspend fun renewSession(refreshToken: String): ApiResult<IssuedTokens> =
        client.requestJson<SessionDto>("auth/refresh") { post(RefreshTokenRequestDto(refreshToken)) }.map { it.toDomain() }

    override suspend fun signOut(refreshToken: String): ApiResult<Unit> =
        client.requestText("auth/sign-out") { post(RefreshTokenRequestDto(refreshToken)) }.map {}

    private inline fun <reified T> HttpRequestBuilder.post(body: T) {
        method = HttpMethod.Post
        setBody(TextContent(apiJson.encodeToString(body), ContentType.Application.Json))
    }
}
