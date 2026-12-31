package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpStatus

class LinkPreviewTest : BffTest() {

    @Test
    fun `the link of a store shows its name and its logo`() {
        val page = open("forno-da-vila")

        assertEquals(
            mapOf(
                "og:type" to "website",
                "og:locale" to "pt_BR",
                "og:site_name" to "Forno da Vila",
                "og:title" to "Forno da Vila",
                "og:description" to "Veja o cardápio e faça seu pedido.",
                "og:url" to "https://menulabs.example/forno-da-vila",
                "og:image" to "$SAMPLE_IMAGES_URL/logo-400.svg",
                "og:image:width" to "400",
                "og:image:height" to "200",
                "og:image:alt" to "Forno da Vila",
            ),
            page.preview(),
        )
        assertEquals("Veja o cardápio e faça seu pedido.", page.select("meta[name=description]").attr("content"))
        assertEquals("https://menulabs.example/forno-da-vila", page.select("link[rel=canonical]").attr("href"))
    }

    @Test
    fun `a store without a logo shows its cover`() {
        assertEquals("$SAMPLE_SITE_URL/sample-photos/duplo/0/320.webp", open("brasa-27").preview()["og:image"])
    }

    @Test
    fun `a logo that is always small is shown in its largest size`() {
        val store = storeWithPhotos.store.profile.copy(logo = image("logo", 100 to 50, 200 to 100))

        assertEquals("$SAMPLE_IMAGES_URL/logo-200.svg", store.linkPreview(PortugueseTexts()).image?.url)
    }

    @Test
    fun `a store without images shows its name, and no image of MenuLabs`() {
        val preview = open("marmita-da-lu").preview()

        assertEquals("Marmita da Lu", preview["og:title"])
        assertEquals(emptyList<String>(), preview.keys.filter { it.startsWith("og:image") })
    }

    @Test
    fun `the preview of a closed store is the one of an open store`() {
        val address = "og:url"

        assertEquals(open("brasa-27").preview() - address, open("brasa-27-fechada").preview() - address)
    }

    @Test
    fun `the name of the store is text`() {
        val page = open("hostil")

        assertEquals(HOSTILE_TEXT, page.preview()["og:title"])
        assertEquals(1, page.select("script").size)
    }

    @ParameterizedTest
    @ValueSource(strings = ["loja-que-mudou", "loja-que-mudou/checkout"])
    fun `a page without a store has no preview`(address: String) {
        assertEquals(emptyMap<String, String>(), open(address, HttpStatus.NOT_FOUND).preview())
    }

    private fun Document.preview(): Map<String, String> = select("head meta[property]").associate { it.attr("property") to it.attr("content") }

    private fun open(address: String, status: HttpStatus = HttpStatus.OK): Document {
        val answer = client.get().uri("/$address").exchange().expectStatus().isEqualTo(status).expectBody(String::class.java)
        return Jsoup.parse(checkNotNull(answer.returnResult().responseBody))
    }
}
