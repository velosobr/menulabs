package io.github.velosobr.menulabs.bff.session

enum class RefreshTokenDelivery { COOKIE, BODY }

// Not data classes: the text of a data class shows the password and the tokens.
class RegisterRequest(val name: String, val email: String, val password: String, val refreshTokenDelivery: RefreshTokenDelivery)

class SignInRequest(val email: String, val password: String, val refreshTokenDelivery: RefreshTokenDelivery)

class RefreshTokenRequest(val refreshToken: String?)

class ReauthenticateRequest(val password: String)

class PasswordResetEmailRequest(val email: String)

class ResetPasswordRequest(val token: String, val newPassword: String)

class SessionResponse(val accessToken: String, val expiresInSeconds: Long, val refreshToken: String?)
