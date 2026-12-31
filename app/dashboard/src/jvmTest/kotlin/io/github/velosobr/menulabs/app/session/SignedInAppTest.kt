package io.github.velosobr.menulabs.app.session

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.contractExample
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.press
import io.github.velosobr.menulabs.app.respondJson
import io.github.velosobr.menulabs.app.signInAs
import io.github.velosobr.menulabs.app.startTestApp
import io.github.velosobr.menulabs.app.waitForDescription
import io.github.velosobr.menulabs.app.waitForText
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.writeStringUtf8
import io.ktor.utils.io.writer
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.koin.core.context.stopKoin

private const val EMAIL = "dono@example.com"
private const val PASSWORD = "example-password"
private const val OTHER_EMAIL = "ana@example.com"
private const val OTHER_PASSWORD = "other-password"

@OptIn(ExperimentalTestApi::class)
class SignedInAppTest {

    private val store = FakeSecretStore()
    private val sound = FakeAlertSound()
    private val openChannels = AtomicInteger()
    private val channelsOf = CopyOnWriteArrayList<String>()
    private val storesOf = mutableMapOf(EMAIL to listOf("brasa" to "Brasa 27"), OTHER_EMAIL to listOf("massa" to "Massa da Praça"))

    private val server: FakeSessionServer = FakeSessionServer { request ->
        val email = checkNotNull(emailOfRequest(request.headers[HttpHeaders.Authorization]))
        val path = request.url.encodedPath
        when {
            path == "/api/account" -> respondJson(accountWith(storesOf.getValue(email)))
            path == "/api/stores/vazia/queue" -> respondJson(contractExample("order-queue-empty"))
            path.endsWith("/queue") -> respondJson(queueOf(path.split("/")[3]))
            else -> respond(
                CoroutineScope(Dispatchers.Default).writer { follow(path.split("/")[3], channel) }.channel,
            )
        }
    }

    private fun emailOfRequest(authorization: String?) = server.emailOf(authorization?.removePrefix("Bearer "))

    @AfterEach
    fun tearDown() = stopKoin()

    @Test
    fun `opens the only store of the account, without asking`() = onPhone {
        signInAs(EMAIL, PASSWORD)

        waitForText("Cliente da brasa", isWhole = false)
        onNodeWithText("Suas lojas").assertDoesNotExist()
        assertEquals("""{"refreshToken":"refresh-1","storeId":"brasa"}""", store.secret)
    }

    @Test
    fun `asks which store to open, and remembers it`() = onPhone {
        storesOf[EMAIL] = listOf("brasa" to "Brasa 27", "massa" to "Massa da Praça")
        signInAs(EMAIL, PASSWORD)
        waitForText("Suas lojas")

        onNodeWithText("Massa da Praça").press()

        waitForText("Cliente da massa", isWhole = false)
        assertEquals("""{"refreshToken":"refresh-1","storeId":"massa"}""", store.secret)
    }

    @Test
    fun `opens the last store again, also without a connection`() {
        store.secret = """{"refreshToken":"refresh-1","storeId":"massa"}"""
        server.isUnreachable = true
        onPhone {
            waitForText("Não conseguimos abrir a fila")
            onNodeWithText("E-mail").assertDoesNotExist()
            assertTrue(server.requests.all { it.path == "/api/auth/refresh" })
        }
    }

    @Test
    fun `changes the store, and closes the channel of the previous one`() = onPhone {
        storesOf[EMAIL] = listOf("brasa" to "Brasa 27", "massa" to "Massa da Praça")
        signInAs(EMAIL, PASSWORD)
        waitForText("Suas lojas")
        onNodeWithText("Brasa 27").press()
        waitForText("Cliente da brasa", isWhole = false)

        openStores()
        waitForText("Massa da Praça")
        onNodeWithText("Massa da Praça").press()

        waitForText("Cliente da massa", isWhole = false)
        waitUntil("Only one channel is open") { openChannels.get() == 1 && channelsOf.last() == "massa" }
        waitUntil("The other store left the screen") { onAllNodesWithText("Cliente da brasa", substring = true).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun `changing the store stops the sound, and coming back does not ring for what was seen`() = onPhone {
        storesOf[EMAIL] = listOf("brasa" to "Brasa 27", "vazia" to "Massa da Praça")
        signInAs(EMAIL, PASSWORD)
        waitForText("Suas lojas")
        onNodeWithText("Brasa 27").press()
        waitForText("Pedido novo", isWhole = false)
        waitUntil("It rings") { sound.isPlaying }

        openStores()
        waitUntil("It is quiet", timeoutMillis = 1_000) { !sound.isPlaying }
        openStore("Massa da Praça")
        waitForText("Tudo em dia")
        assertStaysQuiet()

        openStores()
        openStore("Brasa 27")
        waitForText("Pedido novo", isWhole = false)
        onNodeWithText("Pedido novo", substring = true).press()
        waitForDescription("Voltar")
        onNodeWithContentDescription("Voltar").press()

        openStores()
        openStore("Massa da Praça")
        waitForText("Tudo em dia")
        openStores()
        openStore("Brasa 27")
        waitForText("Cliente da brasa", isWhole = false)
        assertStaysQuiet()
    }

    @Test
    fun `signing out stops the sound, also for the next account`() = onPhone {
        storesOf[OTHER_EMAIL] = listOf("vazia" to "Massa da Praça")
        signInAs(EMAIL, PASSWORD)
        waitUntil("It rings", timeoutMillis = 10_000) { sound.isPlaying }
        openStores()
        waitForText("Sair")
        onNodeWithText("Sair").press()
        waitForText("E-mail")
        assertStaysQuiet()

        signInAs(OTHER_EMAIL, OTHER_PASSWORD)
        waitForText("Tudo em dia")
        assertStaysQuiet()
    }

    @Test
    fun `a session that the server ended stops the sound`() = onPhone {
        signInAs(EMAIL, PASSWORD)
        waitUntil("It rings", timeoutMillis = 10_000) { sound.isPlaying }

        server.endSessions()
        openStores()

        waitForText("Entre de novo")
        assertStaysQuiet()
    }

    @Test
    fun `goes back to the queue from the list of stores`() = onPhone {
        signInAs(EMAIL, PASSWORD)
        waitForText("Cliente da brasa", isWhole = false)
        openStores()
        waitForText("Brasa 27")

        onNodeWithContentDescription("Voltar").press()

        waitForText("Cliente da brasa", isWhole = false)
    }

    @Test
    fun `a wide screen shows the name of the store in the menu, and still leads to the way out`() = onScreen(width = 1024) {
        signInAs(EMAIL, PASSWORD)
        waitUntilAtLeastOneExists(hasText("Cliente da brasa"), timeoutMillis = 10_000)
        waitForText("Brasa 27")
        onNodeWithText("Loja aberta").assertDoesNotExist()

        openStores()
        waitForText("Sair")
        onNodeWithText("Sair").press()

        waitForText("E-mail")
    }

    @Test
    fun `sends who has no store to the web, and lets them sign out`() = onPhone {
        storesOf[EMAIL] = emptyList()
        signInAs(EMAIL, PASSWORD)

        waitForText("Você ainda não tem uma loja")
        onNodeWithText("Crie pelo navegador, em menulabs.example.").assertExists()
        onNodeWithText("Sair").press()

        waitForText("E-mail")
    }

    @Test
    fun `signing out closes the channel at once, and the next account sees nothing of the previous one`() = onPhone {
        signInAs(EMAIL, PASSWORD)
        waitForText("Cliente da brasa", isWhole = false)
        waitUntil("The channel is open") { openChannels.get() == 1 }

        openStores()
        waitForText("Sair")
        val leftAt = System.nanoTime()
        onNodeWithText("Sair").press()
        waitForText("E-mail")
        waitUntil("The channel is closed", timeoutMillis = 2_000) { openChannels.get() == 0 }
        assertTrue(System.nanoTime() - leftAt < 3_000_000_000) { "The channel waited for the time of the background" }
        onNodeWithText("Entre de novo").assertDoesNotExist()
        onNodeWithText(EMAIL).assertDoesNotExist()
        assertEquals(null, store.secret)
        waitUntil("The server ended the session", timeoutMillis = 5_000) { server.openSessions == 0 }

        signInAs(OTHER_EMAIL, OTHER_PASSWORD)
        var sawPrevious = false
        waitUntil("The other store is open", timeoutMillis = 10_000) {
            sawPrevious = sawPrevious || onAllNodes(hasText("brasa", substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty()
            onAllNodesWithText("Cliente da massa", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertFalse(sawPrevious)
    }

    @Test
    fun `a session that the server ended closes the queue and explains`() = onPhone {
        signInAs(EMAIL, PASSWORD)
        waitForText("Cliente da brasa", isWhole = false)

        server.endSessions()
        openStores()

        waitForText("Entre de novo")
        onNodeWithText("Cliente da brasa", substring = true).assertDoesNotExist()
        waitUntil("The channel is closed") { openChannels.get() == 0 }
    }

    @Test
    fun `nothing of the session reaches the output`() {
        val written = ByteArrayOutputStream()
        val (output, error) = System.out to System.err
        System.setOut(PrintStream(written, true))
        System.setErr(PrintStream(written, true))
        try {
            onPhone {
                signInAs(EMAIL, PASSWORD)
                waitForText("Cliente da brasa", isWhole = false)
                server.expireAccessTokens()
                openStores()
                waitForText("Sair")
                onNodeWithText("Sair").press()
                waitForText("E-mail")
            }
        } finally {
            System.setOut(output)
            System.setErr(error)
        }

        assertEquals(1, server.renewals)
        val text = written.toString()
        assertFalse(listOf("access-", "refresh-", PASSWORD, EMAIL).any { it in text }) { text }
    }

    private fun ComposeUiTest.openStore(name: String) {
        waitForText(name)
        onNodeWithText(name).press()
    }

    private suspend fun ComposeUiTest.assertStaysQuiet() {
        waitUntil("It is quiet", timeoutMillis = 1_000) { !sound.isPlaying }
        val before = sound.plays
        withContext(Dispatchers.Default) { delay(5_000) }
        waitForIdle()
        assertEquals(before, sound.plays)
    }

    private fun ComposeUiTest.openStores() {
        waitForDescription("Suas lojas")
        onNode(hasContentDescription("Suas lojas")).press()
    }

    private suspend fun follow(storeId: String, channel: ByteWriteChannel) {
        channelsOf += storeId
        openChannels.incrementAndGet()
        try {
            while (true) {
                channel.writeStringUtf8(": alive\n\n")
                channel.flush()
                delay(100)
            }
        } finally {
            openChannels.decrementAndGet()
        }
    }

    private fun accountWith(stores: List<Pair<String, String>>): JsonElement = Json.parseToJsonElement(
        stores.joinToString(",", """{"id":"u","name":"P","email":"e","stores":[""", "]}") { (id, name) -> """{"id":"$id","name":"$name","role":"OWNER"}""" },
    )

    private fun queueOf(storeId: String): JsonElement {
        val example = contractExample("order-queue").toString()
        return Json.parseToJsonElement(example.replace(Regex(""""name":"[^"]*""""), "\"name\":\"Cliente da $storeId\"").let(::onlyFirstOrder))
    }

    private fun onlyFirstOrder(queue: String): String {
        val parsed = Json.parseToJsonElement(queue) as JsonObject
        val orders = parsed.getValue("orders") as JsonArray
        return JsonObject(parsed + ("orders" to JsonArray(orders.take(1)))).toString()
    }

    private fun onPhone(body: suspend ComposeUiTest.() -> Unit) = onScreen(width = 400, body)

    private fun onScreen(width: Int, body: suspend ComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width, height = 900) {
        startTestApp(server.engine(), store, sound)
        setContent { DashboardApp() }
        body()
    }
}
