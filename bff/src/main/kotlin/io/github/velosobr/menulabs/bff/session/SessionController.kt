package io.github.velosobr.menulabs.bff.session

import io.github.velosobr.menulabs.bff.backend.BackendAccountApi
import io.github.velosobr.menulabs.bff.backend.BackendAuthApi
import io.github.velosobr.menulabs.bff.backend.BackendCredentials
import io.github.velosobr.menulabs.bff.backend.BackendPassword
import io.github.velosobr.menulabs.bff.backend.BackendPasswordReset
import io.github.velosobr.menulabs.bff.backend.BackendPasswordResetEmail
import io.github.velosobr.menulabs.bff.backend.BackendRefreshToken
import io.github.velosobr.menulabs.bff.backend.BackendRegistration
import io.github.velosobr.menulabs.bff.backend.BackendSession
import io.github.velosobr.menulabs.bff.dashboard.AccessToken
import io.github.velosobr.menulabs.bff.error.BackendProblems
import io.github.velosobr.menulabs.bff.error.ProblemCode
import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.invalidFields
import io.github.velosobr.menulabs.bff.error.problemOf
import io.github.velosobr.menulabs.bff.limit.ClientNetworks
import io.github.velosobr.menulabs.bff.limit.PasswordLimits
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.HttpClientErrorException

@RestController
@RequestMapping("/api/auth", consumes = [MediaType.APPLICATION_JSON_VALUE])
class SessionController(
    private val backendAuthApi: BackendAuthApi,
    private val backendAccountApi: BackendAccountApi,
    private val backendProblems: BackendProblems,
    private val clientNetworks: ClientNetworks,
    private val passwordLimits: PasswordLimits,
) {

    @PostMapping("/registrations")
    fun registerUser(
        @RequestHeader(HttpHeaders.ORIGIN, required = false) origin: String?,
        @RequestBody request: RegisterRequest,
        client: HttpServletRequest,
    ): ResponseEntity<SessionResponse> {
        val delivery = checkDelivery(origin, request.refreshTokenDelivery)
        val session = passwordLimits.limitRegistration(clientNetworks.networkOf(client)) {
            backendAuthApi.registerUser(BackendRegistration(request.name, request.email, request.password))
        }
        return deliver(session, delivery, HttpStatus.CREATED)
    }

    @PostMapping("/sessions")
    fun signIn(
        @RequestHeader(HttpHeaders.ORIGIN, required = false) origin: String?,
        @RequestBody request: SignInRequest,
        client: HttpServletRequest,
    ): ResponseEntity<SessionResponse> {
        val delivery = checkDelivery(origin, request.refreshTokenDelivery)
        val session = passwordLimits.limitSignIn(clientNetworks.networkOf(client), request.email) {
            backendAuthApi.signIn(BackendCredentials(request.email, request.password))
        }
        return deliver(session, delivery)
    }

    @PostMapping("/refresh")
    fun refreshSession(
        @RequestHeader(HttpHeaders.ORIGIN, required = false) origin: String?,
        @CookieValue(SESSION_COOKIE, required = false) cookie: String?,
        @RequestBody request: RefreshTokenRequest,
        response: HttpServletResponse,
    ): ResponseEntity<SessionResponse> {
        val delivery = deliveryFor(origin)
        if (delivery == RefreshTokenDelivery.BODY) return deliver(renew(tokenOfBody(request)), delivery)
        refuseTokenOfBody(request)
        val session = refreshTokenOf(cookie)?.let(::renewUnlessEnded)
        if (session == null) {
            response.addHeader(HttpHeaders.SET_COOKIE, deletedSessionCookie())
            throw ProblemException(problemOf(HttpStatus.UNAUTHORIZED))
        }
        return deliver(session, delivery)
    }

    @PostMapping("/sign-out")
    fun signOut(
        @RequestHeader(HttpHeaders.ORIGIN, required = false) origin: String?,
        @CookieValue(SESSION_COOKIE, required = false) cookie: String?,
        @RequestBody request: RefreshTokenRequest,
    ): ResponseEntity<Unit> {
        val answer = ResponseEntity.noContent()
        if (deliveryFor(origin) == RefreshTokenDelivery.BODY) {
            backendAuthApi.signOut(BackendRefreshToken(tokenOfBody(request)))
            return answer.build()
        }
        refuseTokenOfBody(request)
        refreshTokenOf(cookie)?.let { backendAuthApi.signOut(BackendRefreshToken(it)) }
        return answer.header(HttpHeaders.SET_COOKIE, deletedSessionCookie()).build()
    }

    @PostMapping("/reauthentication")
    fun reauthenticate(accessToken: AccessToken, @RequestBody request: ReauthenticateRequest): SessionResponse {
        val account = backendAccountApi.getAccount(accessToken.authorization)
        val session = passwordLimits.limitConfirmation(account.id) {
            backendAuthApi.reauthenticate(accessToken.authorization, BackendPassword(request.password))
        }
        return SessionResponse(session.accessToken, session.expiresInSeconds, refreshToken = null)
    }

    @PostMapping("/password-reset-requests")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun requestPasswordReset(@RequestBody request: PasswordResetEmailRequest, client: HttpServletRequest) =
        passwordLimits.limitResetRequest(clientNetworks.networkOf(client)) {
            backendAuthApi.requestPasswordReset(BackendPasswordResetEmail(request.email))
        }

    @PostMapping("/password-resets")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun resetPassword(@RequestBody request: ResetPasswordRequest, client: HttpServletRequest) =
        passwordLimits.limitReset(clientNetworks.networkOf(client)) {
            backendAuthApi.resetPassword(BackendPasswordReset(request.token, request.newPassword))
        }

    private fun deliveryFor(origin: String?) = if (origin == null) RefreshTokenDelivery.BODY else RefreshTokenDelivery.COOKIE

    private fun checkDelivery(origin: String?, asked: RefreshTokenDelivery): RefreshTokenDelivery {
        if (asked != deliveryFor(origin)) throw ProblemException(invalidFields(listOf("refreshTokenDelivery")))
        return asked
    }

    private fun tokenOfBody(request: RefreshTokenRequest): String =
        request.refreshToken ?: throw ProblemException(invalidFields(listOf("refreshToken")))

    private fun refuseTokenOfBody(request: RefreshTokenRequest) {
        if (request.refreshToken != null) throw ProblemException(invalidFields(listOf("refreshToken")))
    }

    private fun renew(refreshToken: String): BackendSession = backendAuthApi.refreshSession(BackendRefreshToken(refreshToken))

    private fun renewUnlessEnded(refreshToken: String): BackendSession? =
        try {
            renew(refreshToken)
        } catch (ex: HttpClientErrorException) {
            if (backendProblems.problemOf(ex)?.code != ProblemCode.UNAUTHORIZED) throw ex
            null
        }

    private fun deliver(
        session: BackendSession,
        delivery: RefreshTokenDelivery,
        status: HttpStatus = HttpStatus.OK,
    ): ResponseEntity<SessionResponse> {
        val refreshToken = checkNotNull(session.refreshToken) { "The backend did not send a refresh token" }
        val answer = ResponseEntity.status(status)
        if (delivery == RefreshTokenDelivery.BODY) return answer.body(SessionResponse(session.accessToken, session.expiresInSeconds, refreshToken))
        return answer.header(HttpHeaders.SET_COOKIE, sessionCookieOf(refreshToken))
            .body(SessionResponse(session.accessToken, session.expiresInSeconds, refreshToken = null))
    }
}
