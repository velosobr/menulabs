package io.github.velosobr.menulabs.app.access.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.Brand
import io.github.velosobr.menulabs.app.core.presentation.component.InputField
import io.github.velosobr.menulabs.app.core.presentation.component.Notice
import io.github.velosobr.menulabs.app.core.presentation.component.NoticeStyle
import io.github.velosobr.menulabs.app.core.presentation.component.PasswordField
import io.github.velosobr.menulabs.app.core.presentation.component.WebAddressText
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.sign_in
import io.github.velosobr.menulabs.app.resources.sign_in_email
import io.github.velosobr.menulabs.app.resources.sign_in_email_invalid
import io.github.velosobr.menulabs.app.resources.sign_in_email_missing
import io.github.velosobr.menulabs.app.resources.sign_in_failed
import io.github.velosobr.menulabs.app.resources.sign_in_forgot_password
import io.github.velosobr.menulabs.app.resources.sign_in_no_account
import io.github.velosobr.menulabs.app.resources.sign_in_password
import io.github.velosobr.menulabs.app.resources.sign_in_password_missing
import io.github.velosobr.menulabs.app.resources.sign_in_paused
import io.github.velosobr.menulabs.app.resources.sign_in_paused_a_while
import io.github.velosobr.menulabs.app.resources.sign_in_paused_one_minute
import io.github.velosobr.menulabs.app.resources.sign_in_paused_text
import io.github.velosobr.menulabs.app.resources.sign_in_refused
import io.github.velosobr.menulabs.app.resources.sign_in_refused_text
import io.github.velosobr.menulabs.app.resources.sign_in_session_ended
import io.github.velosobr.menulabs.app.resources.sign_in_session_ended_text
import io.github.velosobr.menulabs.app.resources.sign_in_text
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val formWidth = 420.dp

/** @param isExpired The server ended the previous session. */
@Composable
fun SignInRoot(isExpired: Boolean, viewModel: SignInViewModel = koinViewModel { parametersOf(isExpired) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SignInScreen(state, viewModel::onAction)
}

@Composable
fun SignInScreen(state: SignInState, onAction: (SignInAction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space5),
        ) {
            Column(Modifier.widthIn(max = formWidth).fillMaxWidth(), Arrangement.spacedBy(DesignTokens.space3)) {
                Brand(Modifier.padding(bottom = 20.dp))
                Text(stringResource(Res.string.sign_in), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(Res.string.sign_in_text), color = MaterialTheme.colorScheme.onSurfaceVariant)
                state.notice?.let { NoticeOf(it) }
                SignInForm(state, onAction)
                val address = state.site.address
                Column(Modifier.padding(top = DesignTokens.space2), Arrangement.spacedBy(DesignTokens.space2)) {
                    WebAddressText(stringResource(Res.string.sign_in_no_account, address), address, state.site.signUpUrl)
                    WebAddressText(stringResource(Res.string.sign_in_forgot_password, address), address, state.site.recoverPasswordUrl)
                }
            }
        }
    }
}

@Composable
private fun SignInForm(state: SignInState, onAction: (SignInAction) -> Unit) {
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    LaunchedEffect(state.attempts) {
        when (state.fieldToFix) {
            SignInField.EMAIL -> emailFocus.requestFocus()
            SignInField.PASSWORD -> passwordFocus.requestFocus()
            null -> Unit
        }
    }
    Column(Modifier.padding(top = DesignTokens.space2), Arrangement.spacedBy(DesignTokens.space4)) {
        InputField(
            value = state.email,
            onValueChange = { onAction(SignInAction.OnEmailChange(it)) },
            label = stringResource(Res.string.sign_in_email),
            error = when (state.emailError) {
                FieldError.MISSING -> stringResource(Res.string.sign_in_email_missing)
                FieldError.INVALID -> stringResource(Res.string.sign_in_email_invalid)
                null -> null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false, imeAction = ImeAction.Next),
            contentType = ContentType.Username + ContentType.EmailAddress,
            modifier = Modifier.focusRequester(emailFocus),
        )
        PasswordField(
            value = state.password,
            onValueChange = { onAction(SignInAction.OnPasswordChange(it)) },
            label = stringResource(Res.string.sign_in_password),
            error = state.passwordError?.let { stringResource(Res.string.sign_in_password_missing) },
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { onAction(SignInAction.OnSignInClick) }),
            modifier = Modifier.focusRequester(passwordFocus),
        )
        ActionButton(
            text = stringResource(Res.string.sign_in),
            onClick = { onAction(SignInAction.OnSignInClick) },
            isLoading = state.isSending,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun NoticeOf(notice: SignInNotice) {
    when (notice) {
        SignInNotice.SessionEnded ->
            Notice(stringResource(Res.string.sign_in_session_ended), stringResource(Res.string.sign_in_session_ended_text), NoticeStyle.INFO)
        SignInNotice.Refused ->
            Notice(stringResource(Res.string.sign_in_refused), stringResource(Res.string.sign_in_refused_text), NoticeStyle.ERROR)
        is SignInNotice.Paused -> {
            val title = when (val minutes = notice.minutes) {
                null -> stringResource(Res.string.sign_in_paused_a_while)
                1 -> stringResource(Res.string.sign_in_paused_one_minute)
                else -> stringResource(Res.string.sign_in_paused, minutes)
            }
            Notice(title, stringResource(Res.string.sign_in_paused_text), NoticeStyle.WARNING)
        }
        is SignInNotice.Failed ->
            Notice(stringResource(Res.string.sign_in_failed), stringResource(notice.error.message), NoticeStyle.ERROR)
    }
}
