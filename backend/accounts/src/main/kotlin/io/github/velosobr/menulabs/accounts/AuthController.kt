package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ProblemException
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

class SessionResponse(val accessToken: String, val expiresInSeconds: Long, val refreshToken: String?)

@RestController
@RequestMapping("/auth")
class AuthController(
    private val accounts: Accounts,
    private val sessions: Sessions,
    private val passwordResetRequests: PasswordResetRequests,
    private val passwordResets: PasswordResets,
) {

    @PostMapping("/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    fun registerUser(@Valid @RequestBody request: RegisterRequest): SessionResponse =
        accounts.registerAccount(request.name, request.email, request.password).toResponse()

    @PostMapping("/sessions")
    fun signIn(@Valid @RequestBody request: SignInRequest): SessionResponse =
        accounts.signIn(request.email, request.password).toResponse()

    @PostMapping("/refresh")
    fun refreshSession(@Valid @RequestBody request: RefreshTokenRequest): SessionResponse =
        sessions.renewSession(request.refreshToken)?.toResponse() ?: throw ProblemException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED")

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun signOut(@Valid @RequestBody request: RefreshTokenRequest) = sessions.endSession(request.refreshToken)

    @PostMapping("/reauthentication")
    fun reauthenticate(@AuthenticationPrincipal token: Jwt, @Valid @RequestBody request: ReauthenticateRequest): SessionResponse =
        accounts.confirmPassword(token.userId, token.sessionId, request.password).toResponse()

    @PostMapping("/password-reset-requests")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun requestPasswordReset(@Valid @RequestBody request: PasswordResetEmailRequest) = passwordResetRequests.requestLink(request.email)

    @PostMapping("/password-resets")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest) = passwordResets.resetPassword(request.token, request.newPassword)

    private fun IssuedSession.toResponse() = SessionResponse(accessToken, ACCESS_TOKEN_LIFETIME.toSeconds(), refreshToken)
}
