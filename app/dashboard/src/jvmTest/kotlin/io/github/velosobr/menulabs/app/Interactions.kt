package io.github.velosobr.menulabs.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilExactlyOneExists

/** For what takes real time, on a busy computer. */
const val PATIENCE = 10_000L

val signInButton = hasText("Entrar") and hasClickAction()

/** Clicks on the thread of the interface, as the system does. The navigation refuses any other. */
fun SemanticsNodeInteraction.press() = performSemanticsAction(SemanticsActions.OnClick)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.waitForText(text: String, isWhole: Boolean = true) =
    waitUntilExactlyOneExists(hasText(text, substring = !isWhole), timeoutMillis = PATIENCE)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.waitForDescription(text: String) = waitUntilAtLeastOneExists(hasContentDescription(text), timeoutMillis = PATIENCE)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.signInAs(email: String, password: String) {
    waitForText("E-mail")
    onNodeWithText("E-mail").performTextReplacement(email)
    onNodeWithText("Senha").performTextReplacement(password)
    onNode(signInButton).press()
}
