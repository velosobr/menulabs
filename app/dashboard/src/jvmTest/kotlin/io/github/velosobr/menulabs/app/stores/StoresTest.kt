package io.github.velosobr.menulabs.app.stores

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.dashboardModule
import io.github.velosobr.menulabs.app.respondJson
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

@OptIn(ExperimentalTestApi::class)
class StoresTest {

    @AfterEach
    fun tearDown() = stopKoin()

    @Test
    fun `shows the stores of the account`() = runComposeUiTest {
        openApp { respondJson(contractExample("account")) }

        waitForText("Açaí do Brunão")
        onNodeWithText("Responsável").assertIsDisplayed()
    }

    @Test
    fun `invites who has no store`() = runComposeUiTest {
        openApp { respondJson(contractExample("account-without-store")) }

        waitForText("Você ainda não tem uma loja.")
    }

    @Test
    fun `keeps working when the API adds a field and a role`() = runComposeUiTest {
        openApp { respondJson(contractExample("account").withNewFieldAndRole()) }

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
                respondJson(contractExample("account"))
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
            check(request.url.encodedPath == "/api/account") { "Unexpected request" }
            answer(request)
        }
        startKoin { modules(dashboardModule("https://api.example.com/api", "desktop/0.1.0", engine)) }
        setContent { DashboardApp(storeId = null) }
    }

    private fun ComposeUiTest.waitForText(text: String) = waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)

    private fun JsonElement.withNewFieldAndRole(): JsonElement = Json.parseToJsonElement(
        toString().replace("\"role\":\"OWNER\"", "\"role\":\"COURIER\",\"newField\":{\"a\":1}"),
    )
}
