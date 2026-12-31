package io.github.velosobr.menulabs.app.core.data.session

import kotlinx.serialization.Serializable

@Serializable
internal class SignInRequestDto(val email: String, val password: String, val refreshTokenDelivery: String)

@Serializable
internal class RefreshTokenRequestDto(val refreshToken: String)

@Serializable
internal class SessionDto(val accessToken: String, val refreshToken: String)

@Serializable
internal class StoredSessionDto(val refreshToken: String, val storeId: String? = null)
