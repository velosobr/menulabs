package io.github.velosobr.menulabs.bff.session

import org.springframework.http.ResponseCookie
import java.time.Duration

internal const val SESSION_COOKIE = "__Secure-menulabs-session"
private const val MAX_TOKEN_LENGTH = 200
private val lifetime = Duration.ofDays(60)

internal fun sessionCookieOf(refreshToken: String): String = cookie(refreshToken, lifetime)

internal fun deletedSessionCookie(): String = cookie("", Duration.ZERO)

internal fun refreshTokenOf(cookie: String?): String? = cookie?.takeIf { it.isNotBlank() && it.length <= MAX_TOKEN_LENGTH }

private fun cookie(value: String, maxAge: Duration): String = ResponseCookie.from(SESSION_COOKIE, value)
    .httpOnly(true)
    .secure(true)
    .sameSite("Strict")
    .path("/api/auth")
    .maxAge(maxAge)
    .build()
    .toString()
