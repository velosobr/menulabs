package io.github.velosobr.menulabs.bff.storefront.page

import com.sun.net.httpserver.HttpExchange
import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.respond
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.context.annotation.Import
import java.net.URI

@Import(FailingPageController::class)
class PageErrorTest : BffTest() {

    @ParameterizedTest
    @ValueSource(strings = ["/loja-que-mudou", "/Forno-Da-Vila", "/%3Cscript%3E"])
    fun `an unknown address shows that the store was not found, without any brand`(uri: String) {
        val page = open(uri, expectedStatus = 404)

        assertEquals("Não achamos esta loja", page.select("h1").text())
        assertEquals("Não achamos esta loja", page.title())
        assertEquals(0, page.select("style, a").size)
    }

    @Test
    fun `an unexpected failure offers another try and hides the reason`() {
        val page = open("/failing-pages/unexpected", expectedStatus = 500)

        assertEquals("Não conseguimos abrir o cardápio", page.select("h1").text())
        assertEquals("", page.select("a.button").attr("href"))
        assertFalse(page.html().contains(FAILURE_REASON))
    }

    @Test
    fun `a failure of the backend keeps the status that the API would have`() {
        backend.answer = { it.respond(500, """{"reason":"$FAILURE_REASON"}""") }
        assertFalse(open("/failing-pages/backend", expectedStatus = 500).html().contains(FAILURE_REASON))

        backend.answer = HttpExchange::close
        assertEquals("Tentar de novo", open("/failing-pages/backend", expectedStatus = 503).select("a.button").text())
    }

    private fun open(uri: String, expectedStatus: Int): Document {
        val html = client.get().uri(URI("$baseUrl$uri")).exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectHeader().contentType("text/html;charset=UTF-8")
            .expectHeader().exists("Content-Security-Policy")
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
