package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.sample.SampleMenu
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderDraftItem
import io.github.velosobr.menulabs.shared.OrderPrice
import io.github.velosobr.menulabs.shared.PaymentChoice
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.priceOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@ActiveProfiles("local")
class OrderFromStoreTest : StoreSettingsTest() {

    @Autowired
    private lateinit var sampleMenu: SampleMenu

    @Autowired
    private lateinit var storeOrderRules: StoreOrderRules

    private val water = Product("agua", "Água", available = true, price = Money(1000), groups = emptyList())

    @BeforeEach
    fun createMenu() = sampleMenu.createIfMissing(StoreId(UUID.fromString(store.id)))

    @Test
    fun `an open store with pickup accepts the order`() {
        openForPickup()

        assertEquals(2200, order().json(expectedStatus = 201)["total"].asInt())
    }

    @Test
    fun `a store that did not choose how it is paid refuses the order`() {
        saveHours(allWeek).expectStatus().isOk
        saveFulfillment(fulfillment(pickupEnabled = true)).expectStatus().isOk

        assertEquals(parse("""[{"code":"PAYMENT_METHOD_NOT_AVAILABLE","path":"payment.method"}]"""), errorsOf(order()))
    }

    @Test
    fun `a store that accepts Pix takes the order with the payment pending, until it turns Pix off`() {
        openForPickup()
        val account = """{"key":"12345678909","receiverName":"Pastel da Feira","receiverCity":"Cidade Exemplo"}"""
        accept("PIX", version = 2, pix = account)

        val accepted = order(payment = "PIX").json(expectedStatus = 201)
        assertEquals("PENDING", accepted["payment"]["status"].asString())
        accept("CASH", version = 3, pix = account)

        assertEquals(listOf("PAYMENT_METHOD_NOT_AVAILABLE"), errorsOf(order(payment = "PIX")).values().map { it["code"].asString() })
        assertEquals(listOf(accepted), queue())
    }

    @Test
    fun `a closed store refuses the order and says when it opens`() {
        openForPickup()
        val tomorrow = LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(1)
        saveHours("[${interval(tomorrow.dayOfWeek.name, "18:00", "02:00")}]", version = 2).expectStatus().isOk

        val opening = tomorrow.atTime(18, 0).atZone(ZoneId.of("America/Sao_Paulo")).toEpochSecond()
        assertEquals(parse("""[{"code":"STORE_CLOSED","params":{"nextOpening":$opening}}]"""), errorsOf(order()))
        assertEquals(emptyList<JsonNode>(), queue())
    }

    @Test
    fun `a store without hours has no next opening to tell`() {
        openForPickup()
        saveHours("[]", version = 2).expectStatus().isOk

        assertEquals(parse("""[{"code":"STORE_CLOSED"}]"""), errorsOf(order()))
    }

    @Test
    fun `a pause refuses the next order and keeps the ones that were accepted`() {
        openForPickup()
        val accepted = order().json(expectedStatus = 201)

        pause().expectStatus().isOk

        assertEquals(parse("""[{"code":"STORE_PAUSED"}]"""), errorsOf(order()))
        assertEquals(listOf(accepted), queue())
        pause(false).expectStatus().isOk
        order().expectStatus().isCreated
    }

    @Test
    fun `a closed store is told together with the other problems`() {
        openForPickup()
        pause().expectStatus().isOk

        val codes = errorsOf(order(expectedTotal = 1, payment = "PIX")).values().map { it["code"].asString() }

        assertEquals(setOf("STORE_PAUSED", "PAYMENT_METHOD_NOT_AVAILABLE", "TOTAL_CHANGED"), codes.toSet())
    }

    @Test
    fun `a store that was not configured refuses the order`() {
        accept("CASH", "CARD")
        saveHours(allWeek).expectStatus().isOk

        assertEquals(parse("""[{"code":"FULFILLMENT_NOT_AVAILABLE","path":"fulfillment"}]"""), errorsOf(order()))
    }

    @Test
    fun `a store that does not exist is not found`() {
        assertEquals("NOT_FOUND", order(storeId = "${UUID.randomUUID()}").code(expectedStatus = 404))
        assertNull(storeOrderRules.findOrderRules(StoreId(UUID.randomUUID()), Instant.now()))
    }

    @Test
    fun `the hours that pass midnight count for the order`() {
        saveHours("[${interval("FRIDAY", "18:00", "02:00")}]").expectStatus().isOk

        assertEquals(StoreAvailability(), rulesOf(at = Instant.parse("2026-12-19T04:59:59Z")).availability)
        assertEquals("STORE_CLOSED", rulesOf(at = Instant.parse("2026-12-19T05:00:00Z")).availability.reason?.name)
    }

    @Test
    fun `a cart with the old fee is refused with both totals`() {
        accept("CASH")
        saveFulfillment(fulfillment(byNeighborhood(area("centro", "Centro", 400), area("porto", "Porto", 900)))).expectStatus().isOk
        assertEquals(listOf(1400L, 1900L), listOf("centro", "porto").map { (deliverTo(it) as Validated.Valid).value.total.minorUnits })

        saveFulfillment(fulfillment(byNeighborhood(area("centro", "Centro", 600))), version = 2).expectStatus().isOk

        val problem = (deliverTo("centro", expectedTotal = 1400) as Validated.Invalid).errors.single()
        assertEquals("TOTAL_CHANGED", problem.code.name)
        assertEquals(mapOf("expected" to 1400L, "actual" to 1600L), problem.params)
        assertEquals("NEIGHBORHOOD_NOT_SERVED", codeOf(deliverTo("porto")))
    }

    @Test
    fun `the neighborhood of another store is not served`() {
        accept("CASH")
        val otherOwner = openAccount()
        val other = createStore(otherOwner, "$slug-other").json(expectedStatus = 201)
        change("fulfillment", """{"version":1,"fulfillment":${fulfillment(byNeighborhood(area("porto", "Porto", 0)))}}""", other.id, otherOwner).expectStatus().isOk
        saveFulfillment(fulfillment(byNeighborhood(area("centro", "Centro", 400)))).expectStatus().isOk

        assertEquals("NEIGHBORHOOD_NOT_SERVED", codeOf(deliverTo("porto")))
    }

    @Test
    fun `the minimum is only for deliveries`() {
        accept("CASH")
        saveFulfillment(fulfillment(byNeighborhood(area("centro", "Centro", 400)), pickupEnabled = true, minimumOrder = 1001)).expectStatus().isOk

        assertEquals("BELOW_MINIMUM_ORDER", codeOf(deliverTo("centro")))
        assertEquals(1000L, (price(draft(Fulfillment.PICKUP)) as Validated.Valid).value.total.minorUnits)
    }

    private fun openForPickup() {
        saveHours(allWeek).expectStatus().isOk
        saveFulfillment(fulfillment(pickupEnabled = true)).expectStatus().isOk
        accept("CASH", "CARD")
    }

    private fun accept(vararg methods: String, version: Int = 1, pix: String? = null) {
        val chosen = methods.joinToString { "\"$it\"" }
        change("payment", """{"version":$version,"payment":{"methods":[$chosen],"pix":$pix}}""").expectStatus().isOk
    }

    private fun order(
        storeId: String = store.id,
        payment: String = "CARD",
        expectedTotal: Long = 2200,
    ): RestTestClient.ResponseSpec = post(
        "/stores/$storeId/orders",
        """
        {"items":[{"productId":"x-salada","quantity":1}],"fulfillment":"PICKUP","payment":{"method":"$payment"},"expectedTotal":$expectedTotal,
         "customer":{"name":"Marina Teste","phone":"+5511900000000"}}
        """,
    )

    private fun errorsOf(answer: RestTestClient.ResponseSpec): JsonNode = answer.json(expectedStatus = 422)["errors"]

    private fun queue(): List<JsonNode> = send(HttpMethod.GET, "/stores/${store.id}/queue", owner).json(expectedStatus = 200)["orders"].values().toList()

    private fun rulesOf(at: Instant = Instant.now()) = checkNotNull(storeOrderRules.findOrderRules(StoreId(UUID.fromString(store.id)), at))

    private fun draft(fulfillment: Fulfillment, neighborhoodId: String? = null, expectedTotal: Long? = null) = OrderDraft(
        items = listOf(OrderDraftItem(water.id, ProductSelection(), quantity = 1)),
        fulfillment = fulfillment,
        neighborhoodId = neighborhoodId,
        payment = PaymentChoice(PaymentMethod.CASH),
        expectedTotal = expectedTotal?.let(::Money),
    )

    private fun price(draft: OrderDraft): Validated<OrderPrice> = priceOrder(draft, rulesOf().settings, mapOf(water.id to water))

    private fun deliverTo(neighborhoodId: String, expectedTotal: Long? = null) = price(draft(Fulfillment.DELIVERY, neighborhoodId, expectedTotal))

    private fun codeOf(price: Validated<OrderPrice>): String = (price as Validated.Invalid).errors.single().code.name
}
