package io.github.velosobr.menulabs.app.core.domain.session

import io.github.velosobr.menulabs.app.core.domain.ApiResult

class IssuedTokens(val accessToken: String, val refreshToken: String)

interface SessionApi {
    suspend fun signIn(email: String, password: String): ApiResult<IssuedTokens>
    suspend fun renewSession(refreshToken: String): ApiResult<IssuedTokens>
    suspend fun signOut(refreshToken: String): ApiResult<Unit>
}
