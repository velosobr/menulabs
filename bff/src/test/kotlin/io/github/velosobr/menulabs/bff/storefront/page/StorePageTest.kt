package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.otherSampleStore
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import java.security.MessageDigest
import kotlin.io.encoding.Base64

class StorePageTest : BffTest() {

    @Test
    fun `the page arrives with the store and its products`() {
        val page = open("forno-da-vila")

        assertEquals("Forno da Vila", page.title())
        assertEquals("pt-BR", page.selectFirst("html")?.attr("lang"))
        assertEquals("Forno da Vila", page.select("h1").text())
        assertEquals(listOf("Pizzas", "Bebidas"), page.select("h2").eachText())
        assertEquals(listOf("Marguerita", "Quatro queijos", pizza.name, "Água"), page.select("h3").eachText())
        assertEquals(listOf("R$ 42,00", "R$ 1.248,90", "A partir de R$ 46,00", "R$ 4,00"), page.select(".price").eachText().map { it.replace('\u00a0', ' ') })
        assertEquals("Feito com MenuLabs, de código aberto", page.select("footer").text())
    }

    @ParameterizedTest
    @ValueSource(strings = ["forno-da-vila", "marmita-da-lu", "hostil"])
    fun `every link inside the page has a target, so it works without scripts`(slug: String) {
        val page = open(slug)

        val targets = page.select("a[href^=#]").map { it.attr("href").removePrefix("#") }

        assertTrue(targets.size >= 2)
        targets.forEach { assertEquals(1, page.select("[id]").count { element -> element.id() == it }, it) }
    }

    @Test
    fun `text of the store never becomes markup`() {
        val page = open("hostil")

        assertEquals(HOSTILE_TEXT, page.title())
        listOf("h1", "h2", "h3", ".chip", ".description", ".allergens").forEach { assertEquals(HOSTILE_TEXT, page.selectFirst(it)?.wholeText(), it) }
        assertEquals("Escolher $HOSTILE_TEXT", page.selectFirst(".add")?.attr("aria-label"))
        assertEquals(1, page.select("script").size)
        assertEquals(0, page.select("img").size)
        assertEquals(emptyList<String>(), page.allElements.flatMap { it.attributes() }.map { it.key }.filter { it.startsWith("on") })
    }

    @Test
    fun `a malformed color is replaced by the default and does not reach the page`() {
        val hostile = open("hostil").selectFirst("style")?.data()

        assertEquals(open(otherSampleStore.profile.slug).selectFirst("style")?.data(), hostile)
        assertTrue(checkNotNull(hostile).contains("--store-color:#17202A;"))
    }

    @Test
    fun `a store with images shows them, and the monogram gives place to the logo`() {
        val page = open("forno-da-vila")

        val cover = checkNotNull(page.selectFirst(".cover img"))
        assertEquals("$SAMPLE_IMAGES_URL/cover-1280.svg", cover.attr("src"))
        assertEquals(
            "$SAMPLE_IMAGES_URL/cover-640.svg 640w, $SAMPLE_IMAGES_URL/cover-1280.svg 1280w",
            cover.attr("srcset"),
        )
        assertEquals(1, page.select(".logo.plate img").size)
        assertEquals("", page.select(".logo").text())
        assertEquals(3, page.select(".photo img[loading=lazy]").size)
        assertEquals(1, page.select(".photo:not(:has(img))").size)
    }

    @Test
    fun `a store without images shows its color and its monogram`() {
        val page = open("marmita-da-lu")

        assertEquals("ML", page.select(".logo").text())
        assertEquals(1, page.select(".cover.plain").size)
        assertEquals(0, page.select("img, .photo").size)
    }

    @Test
    fun `the policy accepts only the BFF and the colors of the store`() {
        val answer = client.get().uri("/forno-da-vila").exchange().expectBody(String::class.java).returnResult()
        val css = checkNotNull(Jsoup.parse(checkNotNull(answer.responseBody)).selectFirst("style")).data()
        val hash = Base64.encode(MessageDigest.getInstance("SHA-256").digest(css.toByteArray()))

        assertEquals(
            "default-src 'none'; script-src 'self'; style-src 'self' 'sha256-$hash'; img-src 'self'; font-src 'self'; " +
                "connect-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'",
            answer.responseHeaders.getFirst("Content-Security-Policy"),
        )
        assertEquals("nosniff", answer.responseHeaders.getFirst("X-Content-Type-Options"))
        assertEquals("same-origin", answer.responseHeaders.getFirst("Referrer-Policy"))
        assertEquals("no-cache", answer.responseHeaders.getFirst(HttpHeaders.CACHE_CONTROL))
    }

    @Test
    fun `styles, scripts, fonts and icons come from the BFF`() {
        val page = open("forno-da-vila")

        val files = page.select("link:not([rel=icon], [rel=canonical])").eachAttr("href") + page.select("script").eachAttr("src") +
            page.select("use").eachAttr("href")

        assertTrue(files.size > 5)
        files.map { it.substringBefore('#') }.toSet().forEach { client.get().uri(it).exchange().expectStatus().isOk() }
        assertEquals(emptyList<String>(), files.filterNot { it.startsWith("/assets/") })
        assertEquals(0, page.select("[style]").size)
    }

    @Test
    fun `a page that did not change is not sent again`() {
        val first = client.get().uri("/forno-da-vila").exchange().expectBody().returnResult().responseHeaders
        val tag = checkNotNull(first.eTag)

        client.get().uri("/forno-da-vila").header(HttpHeaders.IF_NONE_MATCH, tag).exchange()
            .expectStatus().isNotModified()
            .expectBody().isEmpty()
        client.get().uri("/brasa-27").header(HttpHeaders.IF_NONE_MATCH, tag).exchange().expectStatus().isOk()
    }

    private fun open(slug: String): Document {
        val html = client.get().uri("/$slug").exchange()
            .expectStatus().isOk()
            .expectHeader().contentType("text/html;charset=UTF-8")
            .expectBody(String::class.java).returnResult().responseBody
        return Jsoup.parse(checkNotNull(html))
    }
}
