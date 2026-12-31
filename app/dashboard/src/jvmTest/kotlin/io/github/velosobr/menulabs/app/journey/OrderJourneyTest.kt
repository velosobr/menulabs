package io.github.velosobr.menulabs.app.journey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.AppConfig
import io.github.velosobr.menulabs.app.DashboardApp
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.github.velosobr.menulabs.app.startDashboard
import java.io.File
import java.net.URI
import java.util.UUID
import java.util.concurrent.Future
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.koin.core.context.stopKoin

private val maxArrival = 5.seconds
private val maxTypicalArrival = 1.seconds
private val lost = 10.seconds
private val longestReconnection = 30.seconds + lost
private val longestOpening = 30.seconds
private val longestConfirmation = 30.seconds + lost + 5.seconds

private enum class SampleStore(val slug: String, val id: String) {
    BRASA("brasa-27", "b0a5a270-0000-4000-8000-000000000027"),
    MASSA("massa-da-praca", "b0a5a270-0000-4000-8000-000000000028"),
}

@Tag("local-environment")
@OptIn(ExperimentalTestApi::class)
class OrderJourneyTest {

    @Test
    fun `every order confirmed on the storefront appears once in the app, in time and only in its store`() = journey {
        repeat(10) { order(SampleStore.BRASA) }
        order(SampleStore.MASSA)
        order(SampleStore.BRASA)

        assertEveryOrderAppearsOnce()
        val times = arrivals.sorted()
        val typical = times[times.size / 2]
        File(System.getProperty("menulabs.report")).writeText(
            """
            | From the customer to the screen of the app | Time | Limit |
            |---|---|---|
            | Slowest of ${times.size} orders | ${times.last().inWholeMilliseconds} ms | ${maxArrival.inWholeMilliseconds} ms (NF-02) |
            | Typical | ${typical.inWholeMilliseconds} ms | ${maxTypicalArrival.inWholeMilliseconds} ms |
            | Fastest | ${times.first().inWholeMilliseconds} ms | |

            """.trimIndent(),
        )
        assertTrue(times.last() <= maxArrival) { "An order took ${times.last()}" }
        assertTrue(typical <= maxTypicalArrival) { "Half of the orders took $typical or more" }
    }

    @Test
    fun `the orders sent while the app has no connection appear when it comes back`() = journey {
        order(SampleStore.BRASA)

        network.goDown()
        val missed = List(3) { order(SampleStore.BRASA, isFollowed = false) }
        assertTrue(missed.none { it.customer in customersIn(SampleStore.BRASA) }) { "The app was still connected" }
        network.comeBack()
        awaitOnScreen(missed.last())
        order(SampleStore.BRASA)

        assertEveryOrderAppearsOnce()
    }

    private data class ShownOrder(val number: String, val customer: String, val details: Set<String>)

    private class Journey(
        private val ui: ComposeUiTest,
        private val customer: Customer,
        val network: NetworkLink,
    ) {
        val arrivals = mutableListOf<Duration>()
        private val run = "Quaresma ${UUID.randomUUID().toString().take(8)}"
        private val sent = SampleStore.entries.associateWith { mutableListOf<ShownOrder>() }

        fun awaitOpenQueues() {
            val queue = hasText("Tudo em dia") or hasText("Recebido")
            for (store in SampleStore.entries) {
                ui.waitUntilAtLeastOneExists(queue and hasAnyAncestor(hasTestTag(store.slug)), longestOpening.inWholeMilliseconds)
            }
        }

        fun order(store: SampleStore, isFollowed: Boolean = true): ShownOrder {
            val name = "Zulmira $run ${sent.values.sumOf { it.size } + 1}"
            val confirmation = customer.placeOrder(store.slug, name)
            val shownAt = if (isFollowed) awaitCustomer(store, name, confirmation) else null
            val confirmed = confirmation.get()
            val order = ShownOrder(confirmed.number.toString(), name, setOf("Recebido", "R$ 22,00", "1 X-salada", "Retirada"))
            sent.getValue(store) += order
            if (isFollowed) {
                checkNotNull(shownAt) { "Lost: the app of ${store.slug} did not show order ${order.number}" }
                arrivals += shownAt - confirmed.sentAt
            }
            return order
        }

        fun awaitOnScreen(order: ShownOrder) {
            val (store) = sent.entries.first { order in it.value }
            ui.waitUntil("Order ${order.number} is in the app of ${store.slug}", longestReconnection.inWholeMilliseconds) {
                order.customer in customersIn(store)
            }
        }

        fun customersIn(store: SampleStore): List<String> = shownIn(store).map { it.customer }

        fun assertEveryOrderAppearsOnce() {
            for ((store, orders) in sent) assertEquals(orders.reversed(), shownIn(store)) { "Orders in the app of ${store.slug}" }
        }

        private fun awaitCustomer(store: SampleStore, name: String, confirmation: Future<ConfirmedOrder>): Instant? {
            var shownAt: Instant? = null
            var confirmedAt: Instant? = null
            ui.waitUntil("The storefront confirmed the order of $name", longestConfirmation.inWholeMilliseconds) {
                val now = Clock.System.now()
                if (shownAt == null && name in customersIn(store)) shownAt = now
                if (confirmedAt == null && confirmation.isDone) confirmedAt = now
                confirmedAt?.let { shownAt != null || now - it > lost } ?: false
            }
            return shownAt
        }

        private fun shownIn(store: SampleStore): List<ShownOrder> =
            ui.onAllNodes(hasText(run, substring = true) and hasAnyAncestor(hasTestTag(store.slug))).fetchSemanticsNodes()
                .sortedBy { it.positionInRoot.y }
                .map { node ->
                    val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
                    val customer = texts.first { run in it }
                    val details = texts.drop(1).filterNot { it == customer || it == "agora" || it.startsWith("há ") }
                    ShownOrder(texts.first(), customer, details.toSet())
                }
    }

    private fun journey(steps: Journey.() -> Unit) {
        val site = System.getenv("MENULABS_BFF_URL") ?: "http://127.0.0.1:8081"
        NetworkLink(URI(site)).use { network ->
            Customer(site).use { customer ->
                startDashboard(AppConfig("${network.url}/api", "http://localhost:5173", "desktop/0.1.0"), FakeSecretStore())
                try {
                    runDesktopComposeUiTest(width = 800, height = 8000, testTimeout = 5.minutes) {
                        setContent {
                            Row {
                                SampleStore.entries.forEach { Box(Modifier.width(400.dp).testTag(it.slug)) { DashboardApp() } }
                            }
                        }
                        Journey(this, customer, network).apply { awaitOpenQueues() }.steps()
                    }
                } finally {
                    stopKoin()
                }
            }
        }
    }
}
