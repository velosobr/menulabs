package io.github.velosobr.menulabs.accounts

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

class SessionResponse(val accessToken: String, val expiresInSeconds: Long, val refreshToken: String?)

@RestController
@RequestMapping("/auth")
class AuthController(private val accounts: Accounts) {

    @PostMapping("/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    fun registerUser(@Valid @RequestBody request: RegisterRequest): SessionResponse =
        accounts.registerAccount(request.name, request.email, request.password).toResponse()

    @PostMapping("/sessions")
    fun signIn(@Valid @RequestBody request: SignInRequest): SessionResponse =
        accounts.signIn(request.email, request.password).toResponse()

    private fun IssuedSession.toResponse() = SessionResponse(accessToken, ACCESS_TOKEN_LIFETIME.toSeconds(), refreshToken)
}
