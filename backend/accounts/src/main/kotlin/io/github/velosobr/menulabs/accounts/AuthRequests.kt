package io.github.velosobr.menulabs.accounts

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// Not data classes: the text of a data class shows the password.
class RegisterRequest(
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:NotBlank @field:Email @field:Size(max = 254) val email: String,
    @field:Size(min = 8, max = 128) val password: String,
)

class PasswordResetEmailRequest(@field:NotBlank @field:Email @field:Size(max = 254) val email: String)

class ReauthenticateRequest(@field:Size(max = 128) val password: String)

class RefreshTokenRequest(@field:NotBlank @field:Size(max = 200) val refreshToken: String)

class ResetPasswordRequest(
    @field:NotBlank @field:Size(max = 200) val token: String,
    @field:Size(min = 8, max = 128) val newPassword: String,
)

class SignInRequest(
    @field:Size(max = 254) val email: String,
    @field:Size(max = 128) val password: String,
)
