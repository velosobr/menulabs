package io.github.velosobr.menulabs.app.access.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme

private val filled = SignInState(DashboardSite("https://menulabs.example"), "beatriz@brasa27.example", "12345678")

@Preview
@Composable
private fun FilledPreview() = SignInPreview(filled)

@Preview
@Composable
private fun RefusedPreview() = SignInPreview(filled.copy(notice = SignInNotice.Refused))

@Preview
@Composable
private fun ErrorsPreview() =
    SignInPreview(filled.copy(email = "beatriz@", password = "", emailError = FieldError.INVALID, passwordError = FieldError.MISSING))

@Preview(widthDp = 1024)
@Composable
private fun SendingPreview() = SignInPreview(filled.copy(isSending = true))

@Composable
private fun SignInPreview(state: SignInState) {
    DashboardTheme { Surface(color = MaterialTheme.colorScheme.background) { SignInScreen(state, onAction = {}) } }
}
