package io.github.velosobr.menulabs.bff.backend

import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.service.annotation.PostExchange

interface BackendAuthApi {

    @PostExchange("/auth/registrations")
    fun registerUser(@RequestBody person: BackendRegistration): BackendSession

    @PostExchange("/auth/sessions")
    fun signIn(@RequestBody credentials: BackendCredentials): BackendSession

    @PostExchange("/auth/refresh")
    fun refreshSession(@RequestBody token: BackendRefreshToken): BackendSession

    @PostExchange("/auth/sign-out")
    fun signOut(@RequestBody token: BackendRefreshToken)

    @PostExchange("/auth/password-reset-requests")
    fun requestPasswordReset(@RequestBody email: BackendPasswordResetEmail)

    @PostExchange("/auth/password-resets")
    fun resetPassword(@RequestBody reset: BackendPasswordReset)

    @PostExchange("/auth/reauthentication")
    fun reauthenticate(@RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String, @RequestBody password: BackendPassword): BackendSession
}

// Not data classes: the text of a data class shows the password and the tokens.
class BackendRegistration(val name: String, val email: String, val password: String)

class BackendCredentials(val email: String, val password: String)

class BackendRefreshToken(val refreshToken: String)

class BackendPassword(val password: String)

class BackendPasswordResetEmail(val email: String)

class BackendPasswordReset(val token: String, val newPassword: String)

class BackendSession(val accessToken: String, val expiresInSeconds: Long, val refreshToken: String?)
