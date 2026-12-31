package io.github.velosobr.menulabs.app.access

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.velosobr.menulabs.app.access.presentation.SignInRoot
import io.github.velosobr.menulabs.app.access.presentation.SignInViewModel
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.core.data.createApiClient
import io.github.velosobr.menulabs.app.core.data.session.KtorSessionApi
import io.github.velosobr.menulabs.app.core.data.session.SecretSessionVault
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.github.velosobr.menulabs.app.core.domain.session.SessionState
import io.github.velosobr.menulabs.app.respondJson
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.github.velosobr.menulabs.app.session.FakeSessionServer
import io.github.velosobr.menulabs.app.signInAs
import io.github.velosobr.menulabs.app.signInButton
import io.github.velosobr.menulabs.app.waitForText
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

private const val EMAIL = "dono@example.com"

@OptIn(ExperimentalTestApi::class)
class SignInTest {

    private val server = FakeSessionServer()
    private val opened = mutableListOf<String>()
    private lateinit var session: Session

    @Test
    fun `explains that the session ended, until the next attempt`() = onPhone(isExpired = true) {
        waitForText("Entre de novo")
        onNodeWithText("Sua sessão terminou. Os pedidos da loja estão guardados.").assertExists()

        signInAs(EMAIL, "wrong-password")

        waitForText("E-mail ou senha não conferem")
        onNodeWithText("Entre de novo").assertDoesNotExist()
    }

    @Test
    fun `says that the data is wrong, without saying which, and keeps the e-mail`() = onPhone {
        signInAs(EMAIL, "wrong-password")

        waitForText("E-mail ou senha não conferem")
        onNodeWithText("E-mail").assertTextContains(EMAIL)
        onNodeWithText("Entre de novo").assertDoesNotExist()
    }

    @ParameterizedTest
    @CsvSource(
        "'', 'x', E-mail, Informe seu e-mail.",
        "beatriz@, 'x', E-mail, Use um e-mail como nome@exemplo.com.",
        "dono@example.com, '', Senha, Informe sua senha.",
    )
    fun `points to the field that is wrong, and sends nothing`(email: String, password: String, field: String, error: String) = onPhone {
        signInAs(email, password)

        waitForIdle()
        onNodeWithText(field).assertIsFocused().assert(expectValue(SemanticsProperties.Error, error))
        assertEquals(0, server.requests.size)

        onNodeWithText(field).performTextReplacement("a")
        onNodeWithText(error).assertDoesNotExist()
    }

    @ParameterizedTest
    @CsvSource("240, Espere 4 minutos para tentar", "61, Espere 2 minutos para tentar", "5, Espere 1 minuto para tentar", ", Espere um pouco para tentar")
    fun `says how long to wait after many attempts`(seconds: String?, title: String) = onPhone {
        server.interceptSignIn = {
            val headers = seconds?.let { headersOf("Retry-After", it) } ?: headersOf()
            respond(contractExample("problem-too-many-requests").toString(), HttpStatusCode.TooManyRequests, headers)
        }

        signInAs(EMAIL, "x")

        waitForText(title)
    }

    @Test
    fun `explains a bad connection and keeps what was typed`() = onPhone {
        server.isUnreachable = true
        signInAs(" $EMAIL ", "example-password")
        waitForText("Não foi possível entrar")
        onNodeWithText("Sem resposta do servidor. Confira sua internet e tente de novo.").assertExists()

        server.isUnreachable = false
        onNode(signInButton).performClick()

        awaitSignedIn()
    }

    @Test
    fun `an answer that reveals something becomes the common failure`() = onPhone {
        server.interceptSignIn = { respondJson(contractExample("problem-not-found"), HttpStatusCode.NotFound) }

        signInAs(EMAIL, "x")

        waitForText("Algo deu errado do nosso lado. Tente de novo.")
    }

    @Test
    fun `sends once, also when the button is touched twice`() = onPhone {
        val answer = CompletableDeferred<Unit>()
        server.interceptSignIn = {
            answer.await()
            respondJson(contractExample("problem-invalid-credentials"), HttpStatusCode.UnprocessableEntity)
        }

        signInAs(EMAIL, "x")
        onNode(signInButton).performClick()
        onNodeWithText("Senha").performImeAction()
        waitForIdle()
        onNode(signInButton).assert(expectValue(SemanticsProperties.StateDescription, "Carregando"))
        answer.complete(Unit)

        waitForText("E-mail ou senha não conferem")
        assertEquals(1, server.requests.size)
    }

    @Test
    fun `the keyboard sends the form`() = onPhone {
        waitForText("E-mail")
        onNodeWithText("E-mail").performTextReplacement(EMAIL)
        onNodeWithText("Senha").performTextReplacement("example-password")
        onNodeWithText("Senha").performImeAction()

        awaitSignedIn()
    }

    @Test
    fun `opens the pages of the web dashboard, without the e-mail`() = onPhone {
        waitForText("E-mail")
        onNodeWithText("E-mail").performTextReplacement(EMAIL)

        onNode(hasText("Ainda não tem conta?", substring = true)).performClick()
        onNode(hasText("Esqueceu a senha?", substring = true)).performClick()

        assertEquals(listOf("https://menulabs.example/sign-up", "https://menulabs.example/recover-password"), opened)
        onNodeWithText("Ainda não tem conta? Crie pelo navegador, em menulabs.example.").assertExists()
    }

    @ParameterizedTest
    @CsvSource("android", "desktop")
    fun `continues without a browser`(system: String) {
        val failure = if (system == "android") IllegalArgumentException() else UnsupportedOperationException()
        onPhone(onOpen = { throw failure }) {
            waitForText("E-mail")

            onNode(hasText("Ainda não tem conta?", substring = true)).performClick()

            onNodeWithText("E-mail").assertExists()
        }
    }

    private fun ComposeUiTest.awaitSignedIn() = waitUntil("The person is in", timeoutMillis = 10_000) { session.state.value is SessionState.SignedIn }

    private fun onPhone(isExpired: Boolean = false, onOpen: (String) -> Unit = { opened += it }, body: suspend ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 400, height = 900) {
            val client = createApiClient("https://api.example.com/api", "desktop/0.1.0", server.engine())
            session = Session(KtorSessionApi(client), SecretSessionVault(FakeSecretStore(), Dispatchers.IO), CoroutineScope(SupervisorJob() + Dispatchers.Default))
            val viewModel = SignInViewModel(isExpired, session, DashboardSite("https://menulabs.example"))
            val browser = object : UriHandler {
                override fun openUri(uri: String) = onOpen(uri)
            }
            setContent { CompositionLocalProvider(LocalUriHandler provides browser) { SignInRoot(isExpired, viewModel) } }
            body()
        }
}
