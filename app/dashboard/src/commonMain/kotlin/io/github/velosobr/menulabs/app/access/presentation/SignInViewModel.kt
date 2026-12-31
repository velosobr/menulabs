package io.github.velosobr.menulabs.app.access.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.access.domain.isEmail
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.domain.session.Session
import kotlin.math.ceil
import kotlin.time.DurationUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val explainedErrors = setOf(ApiError.NETWORK, ApiError.SERVICE_UNAVAILABLE, ApiError.APP_UPDATE_REQUIRED)

enum class FieldError { MISSING, INVALID }

enum class SignInField { EMAIL, PASSWORD }

sealed interface SignInNotice {
    data object SessionEnded : SignInNotice
    data object Refused : SignInNotice
    data class Paused(val minutes: Int?) : SignInNotice
    data class Failed(val error: ApiError) : SignInNotice
}

/** Not a data class, because its text would show the password. */
class SignInState(
    val site: DashboardSite,
    val email: String = "",
    val password: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val notice: SignInNotice? = null,
    val isSending: Boolean = false,
    val attempts: Int = 0,
) {
    val fieldToFix = when {
        emailError != null -> SignInField.EMAIL
        passwordError != null -> SignInField.PASSWORD
        else -> null
    }

    fun copy(
        email: String = this.email,
        password: String = this.password,
        emailError: FieldError? = this.emailError,
        passwordError: FieldError? = this.passwordError,
        notice: SignInNotice? = this.notice,
        isSending: Boolean = this.isSending,
        attempts: Int = this.attempts,
    ) = SignInState(site, email, password, emailError, passwordError, notice, isSending, attempts)
}

sealed interface SignInAction {
    class OnEmailChange(val email: String) : SignInAction
    class OnPasswordChange(val password: String) : SignInAction
    data object OnSignInClick : SignInAction
}

class SignInViewModel(isExpired: Boolean, private val session: Session, site: DashboardSite) : ViewModel() {

    private val _state = MutableStateFlow(SignInState(site, notice = SignInNotice.SessionEnded.takeIf { isExpired }))
    val state = _state.asStateFlow()

    fun onAction(action: SignInAction) {
        when (action) {
            is SignInAction.OnEmailChange -> _state.update { it.copy(email = action.email, emailError = null) }
            is SignInAction.OnPasswordChange -> _state.update { it.copy(password = action.password, passwordError = null) }
            SignInAction.OnSignInClick -> signIn()
        }
    }

    private fun signIn() {
        val current = _state.value
        if (current.isSending) return
        val typedEmail = current.email.trim()
        val checked = current.copy(
            emailError = when {
                typedEmail.isEmpty() -> FieldError.MISSING
                !isEmail(typedEmail) -> FieldError.INVALID
                else -> null
            },
            passwordError = FieldError.MISSING.takeIf { current.password.isEmpty() },
            attempts = current.attempts + 1,
        )
        if (checked.fieldToFix != null) {
            _state.value = checked
            return
        }
        _state.value = checked.copy(notice = null, isSending = true)
        viewModelScope.launch {
            val answer = session.signIn(typedEmail, current.password)
            if (answer is ApiResult.Failure) _state.update { it.copy(notice = answer.toNotice(), isSending = false) }
        }
    }

    private fun ApiResult.Failure.toNotice(): SignInNotice = when (error) {
        ApiError.INVALID_CREDENTIALS -> SignInNotice.Refused
        ApiError.TOO_MANY_REQUESTS -> SignInNotice.Paused(retryAfter?.let { ceil(it.toDouble(DurationUnit.MINUTES)).toInt().coerceAtLeast(1) })
        in explainedErrors -> SignInNotice.Failed(error)
        else -> SignInNotice.Failed(ApiError.UNKNOWN)
    }
}
