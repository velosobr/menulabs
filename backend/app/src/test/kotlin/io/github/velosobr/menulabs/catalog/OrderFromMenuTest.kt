package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.sample.SampleSettings
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.shared.SelectedOption
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.priceProduct
import io.github.velosobr.menulabs.stores.allWeek
import io.github.velosobr.menulabs.stores.fulfillment
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import java.util.UUID

class OrderFromMenuTest {

    @Nested
    @ActiveProfiles("local")
    inner class InTheLocalProfile : MenuOrdersTest() {

        @Autowired
        private lateinit var storeMenus: StoreMenus

        @Autowired
        private lateinit var sampleSettings: SampleSettings

        @BeforeEach
        fun openForPickup() = sampleSettings.saveIfNeverChanged(StoreId(UUID.fromString(store)))

        @Test
        fun `an order follows the current price`() {
            manage(HttpMethod.PUT, "products/$soup", """{"version":1,"product":${simpleProduct(price = 2100)}}""").expectStatus().isOk

            val problem = orderOne(soup, expectedTotal = 1800).json(expectedStatus = 422)

            assertEquals(parse("""[{"code":"TOTAL_CHANGED","path":"expectedTotal","params":{"expected":1800,"actual":2100}}]"""), problem["errors"])
            assertEquals(2100, orderOne(soup, expectedTotal = 2100).json(expectedStatus = 201)["total"].asInt())
        }

        @Test
        fun `a product that sold out is refused until it comes back`() {
            sellOut("""{"productId":"$soup"}""", available = false)
            assertUnavailable(orderOne(soup, expectedTotal = 1800))

            sellOut("""{"productId":"$soup"}""", available = true)
            orderOne(soup, expectedTotal = 1800).expectStatus().isCreated
        }

        @Test
        fun `a product of another store is refused`() {
            val (otherStore, otherOwner) = openOtherStore()
            val foreign = createProduct(createCategory("Pastéis", otherStore, otherOwner), simpleProduct("Pastel"), otherStore, otherOwner).id

            assertUnavailable(orderOne(foreign, expectedTotal = 1800))
        }

        @Test
        fun `deleting a product keeps the orders that have it`() {
            val order = orderOne(soup, expectedTotal = 1800).json(expectedStatus = 201)

            manage(HttpMethod.DELETE, "products/$soup").expectStatus().isNoContent

            assertEquals(order, manage(HttpMethod.GET, "queue").json(expectedStatus = 200)["orders"][0])
            assertUnavailable(orderOne(soup, expectedTotal = 1800))
        }

        @Test
        fun `an order with more items than the limit is refused by the rule`() {
            val items = List(70_000) { """{"productId":"p$it","quantity":1}""" }.joinToString()

            assertEquals("RULE_VIOLATION", order(items).code(expectedStatus = 422))
        }

        @Test
        fun `sizes, options and what sold out reach the price of the order`() {
            val sizes = listOf(variant("p", "P", 1500), variant("g", "G", 2500, """{"caldas":{"max":3,"includedQuantity":1}}"""))
            val pancake = createProduct(category, productWith(listOf(group(allowRepeat = true)), sizes, price = null)).id
            val choice = ProductSelection("g", listOf(SelectedOption("caldas", "mel", 2), SelectedOption("caldas", "doce-de-leite", 1)))

            assertEquals(Money(2900), (price(pancake, choice) as Validated.Valid).value.unitPrice)

            sellOut("""{"productId":"$pancake","groupId":"caldas","optionId":"mel"}""", available = false)
            assertEquals(listOf("options.caldas.mel"), (price(pancake, choice) as Validated.Invalid).errors.map { it.path })
        }

        private fun price(productId: String, selection: ProductSelection) =
            priceProduct(storeMenus.findProducts(StoreId(UUID.fromString(store)), setOf(productId)).single(), selection)

        private fun sellOut(target: String, available: Boolean) =
            manage(HttpMethod.PUT, "menu/availability", """{"targets":[$target],"available":$available}""").expectStatus().isNoContent

        private fun assertUnavailable(answer: RestTestClient.ResponseSpec) =
            assertEquals(parse("""[{"code":"PRODUCT_UNAVAILABLE","path":"items[0].productId"}]"""), answer.json(expectedStatus = 422)["errors"])
    }

    @Nested
    inner class OutsideTheLocalProfile : MenuOrdersTest() {

        @Test
        fun `a store with a menu and no settings refuses every order`() {
            assertEquals(setOf("STORE_CLOSED", "FULFILLMENT_NOT_AVAILABLE", "PAYMENT_METHOD_NOT_AVAILABLE"), codesOf(orderOne(soup, expectedTotal = 1800)))
        }

        @Test
        fun `a store that chose how it is paid accepts the order`() {
            manage(HttpMethod.PUT, "hours", """{"version":1,"hours":$allWeek}""").expectStatus().isOk
            manage(HttpMethod.PUT, "fulfillment", """{"version":1,"fulfillment":${fulfillment(pickupEnabled = true)}}""").expectStatus().isOk
            manage(HttpMethod.PUT, "payment", """{"version":1,"payment":{"methods":["CARD"],"pix":null}}""").expectStatus().isOk

            assertEquals(1800, orderOne(soup, expectedTotal = 1800).json(expectedStatus = 201)["total"].asInt())
        }

        @Test
        fun `no store sells before it can say how it is paid`() {
            manage(HttpMethod.PUT, "hours", """{"version":1,"hours":$allWeek}""").expectStatus().isOk
            manage(HttpMethod.PUT, "fulfillment", """{"version":1,"fulfillment":${fulfillment(pickupEnabled = true)}}""").expectStatus().isOk

            assertEquals(setOf("PAYMENT_METHOD_NOT_AVAILABLE"), codesOf(orderOne(soup, expectedTotal = 1800)))
        }

        @Test
        fun `anyone reads the menu, and a store that does not exist has none`() {
            sendWithoutSession("/storefront/stores/$store/menu").let { assertEquals(menu(), it.json(expectedStatus = 200)) }

            assertEquals("NOT_FOUND", sendWithoutSession("/storefront/stores/${UUID.randomUUID()}/menu").code(expectedStatus = 404))
        }

        private fun codesOf(answer: RestTestClient.ResponseSpec) = answer.json(expectedStatus = 422)["errors"].values().map { it["code"].asString() }.toSet()

        private fun sendWithoutSession(path: String) = send(HttpMethod.GET, path, accessToken = null)
    }
}

abstract class MenuOrdersTest : CatalogTest() {

    protected lateinit var category: String
    protected lateinit var soup: String

    @BeforeEach
    fun createSoup() {
        category = createCategory("Sopas")
        soup = createProduct(category, simpleProduct()).id
    }

    protected fun orderOne(productId: String, expectedTotal: Long) = order("""{"productId":"$productId","quantity":1}""", expectedTotal)

    protected fun order(items: String, expectedTotal: Long = 1800, storeId: String = store): RestTestClient.ResponseSpec = post(
        "/stores/$storeId/orders",
        """
        {"items":[$items],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":$expectedTotal,
         "customer":{"name":"Marina Teste","phone":"+5511900000000"}}
        """,
    )
}
