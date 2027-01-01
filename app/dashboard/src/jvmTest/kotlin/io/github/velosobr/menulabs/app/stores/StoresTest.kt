package io.github.velosobr.menulabs.app.stores

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.respondJson
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.github.velosobr.menulabs.app.startTestApp
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.koin.core.context.stopKoin

@OptIn(ExperimentalTestApi::class)
class StoresTest {

    private val accountWithTwoStores = Json.parseToJsonElement(
        contractExample("account").toString().replace(Regex(""""stores":\[(.*)]""")) { match ->
            """"stores":[${match.groupValues[1]},{"id":"store-2","name":"Massa da Praça","role":"OWNER"}]"""
        },
    )

    @AfterEach
    fun tearDown() = stopKoin()

    @Test
    fun `shows the stores of the account`() = runComposeUiTest {
        openApp { respondJson(accountWithTwoStores) }

        waitForText("Açaí do Brunão")
        onAllNodesWithText("Responsável").assertCountEquals(2)
    }

    @Test
    fun `invites who has no store`() = runComposeUiTest {
        openApp { respondJson(contractExample("account-without-store")) }

        waitForText("Você ainda não tem uma loja")
    }

    @Test
    fun `keeps working when the API adds a field and a role`() = runComposeUiTest {
        openApp { respondJson(accountWithTwoStores.withNewFieldAndRole()) }

        waitForText("Açaí do Brunão")
        onNodeWithText("Responsável").assertDoesNotExist()
        onNodeWithText("COURIER").assertDoesNotExist()
    }

    @Test
    fun `explains a failure and tries again`() = runComposeUiTest {
        var failing = true
        openApp {
            if (failing) {
                respondJson(contractExample("problem-app-update-required"), HttpStatusCode.Gone)
            } else {
                respondJson(accountWithTwoStores)
            }
        }
        waitForText("Esta versão do app não funciona mais. Atualize para continuar.")

        failing = false
        onNodeWithText("Tentar de novo").performClick()

        waitForText("Açaí do Brunão")
        onNodeWithText("Tentar de novo").assertDoesNotExist()
    }

    private fun ComposeUiTest.openApp(answer: MockRequestHandler) {
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/auth/refresh" -> respondJson(contractExample("session-body"))
                "/api/account" -> answer(request)
                else -> error("Unexpected request")
            }
        }
        startTestApp(engine, FakeSecretStore("""{"refreshToken":"example"}"""))
        setContent { DashboardApp() }
    }

    private fun ComposeUiTest.waitForText(text: String) = waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)

    private fun JsonElement.withNewFieldAndRole(): JsonElement = Json.parseToJsonElement(
        toString().replace("\"role\":\"OWNER\"", "\"role\":\"COURIER\",\"newField\":{\"a\":1}"),
    )
}
