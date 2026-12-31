package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.BffTest
import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.shared.Money
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDateTime
import java.time.ZoneId

class StoreSituationTest : BffTest() {

    private val zone = ZoneId.of("America/Sao_Paulo")
    private val weekend = hours(listOf(FRIDAY), "18:00", "02:00") +
        hours(listOf(SATURDAY), "11:00", "14:00") + hours(listOf(SATURDAY), "14:00", "23:00") + hours(listOf(SUNDAY), "00:00", "00:00")

    @ParameterizedTest
    @CsvSource(
        "2026-12-18T18:00:00, 2026-12-19T02:00",
        "2026-12-19T01:59:59, 2026-12-19T02:00",
        "2026-12-19T02:00:00,",
        "2026-12-19T12:00:00, 2026-12-19T23:00",
        "2026-12-19T23:00:00,",
        "2026-12-20T00:00:00,",
        "2026-12-20T00:00:01, 2026-12-21T00:00",
    )
    fun `the closing time joins hours that touch and crosses midnight`(now: LocalDateTime, closing: LocalDateTime?) {
        assertEquals(closing, weekend.closingAfter(now.atZone(zone))?.toLocalDateTime())
    }

    @Test
    fun `a store that never closes has no closing time`() {
        assertEquals(null, hours(everyDay, "00:00", "00:00").closingAfter(sampleNow.atZone(zone)))
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "2026-12-30T18:00 | Abre hoje às 18h",
            "2026-12-31T00:30 | Abre amanhã à 0h30",
            "2027-01-01T11:05 | Abre sexta-feira às 11h05",
            "2027-01-05T18:00 | Abre terça-feira às 18h",
            "2027-01-06T17:00 | Abre em 6 de janeiro às 17h",
        ],
    )
    fun `the next opening says the day as people do`(opening: LocalDateTime, expected: String) {
        assertEquals(expected, PortugueseStoreTexts.opensAt(opening, LocalDateTime.parse("2026-12-30T17:00").toLocalDate()))
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "forno-da-vila    | Aberto até 0h | Entrega R$ 5,00 | Mínimo R$ 20,00",
            "marmita-da-lu    | Fechado | Entrega a partir de R$ 4,00 |",
            "roxo-gelado      | Pausado | Entrega R$ 5,00 | Mínimo R$ 20,00",
            "sabor-da-serra   | Aberto | Só retirada |",
            "brasa-27-fechada | Fechado | Entrega R$ 5,00 | Mínimo R$ 20,00",
        ],
    )
    fun `the top says the situation, the fee and the minimum`(slug: String, situation: String, delivery: String, minimum: String?) {
        assertEquals(listOfNotNull(situation, delivery, minimum), open(slug).select(".facts li").eachText().map { it.replace('\u00a0', ' ') })
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "forno-da-vila    |",
            "sabor-da-serra   |",
            "brasa-27-fechada | Abre hoje às 18h Você já pode montar o pedido e enviar quando a loja abrir.",
            "marmita-da-lu    | Abre amanhã às 11h Você já pode montar o pedido e enviar quando a loja abrir.",
            "hostil           | A loja está fechada Você já pode montar o pedido e enviar quando a loja abrir.",
            "roxo-gelado      | A loja pausou os pedidos Você pode montar o pedido. O envio volta quando a loja retomar.",
        ],
    )
    fun `a store that takes no orders says why, and an open one says nothing`(slug: String, notice: String?) {
        assertEquals(notice.orEmpty(), open(slug).select("[role=status]").text())
    }

    @ParameterizedTest
    @CsvSource("marmita-da-lu, 3", "roxo-gelado, 2", "brasa-27-fechada, 52")
    fun `products can be chosen while the store takes no orders`(slug: String, products: Int) {
        assertEquals(products, open(slug).select("a.add").size)
    }

    @Test
    fun `free delivery is said in words`() {
        val menu = storeWithPhotos.menu.copy(fulfillment = Fulfillment(Delivery.Fixed(Money.ZERO), Money.ZERO))

        assertEquals(listOf("Aberto até 0h", "Entrega grátis"), pageOf(storeWithPhotos.store.profile, menu, sampleNow).select(".facts li").eachText())
    }

    @ParameterizedTest
    @CsvSource(
        "storefront-open,   Aberto até 23h, ''",
        "storefront-paused, Pausado,        A loja pausou os pedidos",
    )
    fun `the examples of the contract become a page`(example: String, situation: String, notice: String) {
        val storefront = ClientContract.exampleOf(example)
        ClientContract.assertFollows("Storefront", storefront.toString())
        val saturdayNight = LocalDateTime.parse("2026-12-19T20:00").atZone(zone).toInstant()

        val page = pageOf(storefront["store"].toPublicStore(), storefront.toStoreMenu(), saturdayNight)

        assertEquals(situation, page.select(".facts li").first()?.text())
        assertEquals(notice, page.select("[role=status] strong").text())
        assertEquals(storefront["menu"]["categories"].values().map { it["name"].asString() }, page.select("h2").eachText())
    }

    private fun open(slug: String): Document =
        Jsoup.parse(checkNotNull(client.get().uri("/$slug").exchange().expectBody(String::class.java).returnResult().responseBody))
}
