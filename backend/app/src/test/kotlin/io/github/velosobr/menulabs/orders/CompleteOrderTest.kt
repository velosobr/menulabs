package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.catalog.CatalogTest
import io.github.velosobr.menulabs.catalog.group
import io.github.velosobr.menulabs.catalog.productWith
import io.github.velosobr.menulabs.catalog.simpleProduct
import io.github.velosobr.menulabs.catalog.variant
import io.github.velosobr.menulabs.stores.allWeek
import io.github.velosobr.menulabs.stores.area
import io.github.velosobr.menulabs.stores.byNeighborhood
import io.github.velosobr.menulabs.stores.fulfillment
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.JsonNode

private const val HOME = """{"street":"Rua das Acácias","number":"s/n","complement":" ","neighborhood":"Vila Nova","reference":"portão azul"}"""

@ActiveProfiles("local")
class CompleteOrderTest : CatalogTest() {

    private lateinit var category: String
    private lateinit var pancake: String

    @BeforeEach
    fun openRestaurant() {
        category = createCategory("Panquecas")
        val sizes = listOf(variant("p", "Pequena", 1500), variant("g", "Grande", 2500, """{"caldas":{"max":4,"includedQuantity":2}}"""))
        pancake = createProduct(category, productWith(listOf(group(allowRepeat = true)), sizes, price = null)).id
        manage(HttpMethod.PUT, "hours", """{"version":1,"hours":$allWeek}""").expectStatus().isOk
        serve(byNeighborhood(area("centro", "Centro", 400)), version = 1)
        manage(HttpMethod.PUT, "payment", """{"version":1,"payment":{"methods":["CASH","CARD"],"pix":null}}""").expectStatus().isOk
    }

    @Test
    fun `the order keeps the size, the options, what came free and the note`() {
        val order = order(largePancake(note = " sem açúcar "), expectedTotal = 5400).json(expectedStatus = 201)

        assertEquals(
            parse(
                """
                [{"productName":"Panqueca","variantName":"Grande","quantity":2,"unitPrice":2700,"total":5400,"note":"sem açúcar",
                  "groups":[{"name":"Caldas","includedQuantity":2,"charge":200,
                    "options":[{"name":"Mel","quantity":2,"price":200},{"name":"Doce de leite","quantity":1,"price":300}]}]}]
                """,
            ),
            order["items"],
        )
        assertEquals("STOREFRONT", order["source"].asString())
        assertEquals(order, savedOrder())
    }

    @Test
    fun `an item without a choice has no group, no size and no note`() {
        val soup = createProduct(category, simpleProduct()).id

        val item = order("""{"productId":"$soup","options":[],"quantity":1,"note":"  "}""", expectedTotal = 1800).json(expectedStatus = 201)["items"][0]

        assertEquals(parse("[]"), item["groups"])
        assertTrue(item["variantName"].isNull && item["note"].isNull) { "$item" }
    }

    @Test
    fun `fewer units than the included ones count as they are`() {
        val item = """{"productId":"$pancake","variantId":"g","options":[{"groupId":"caldas","optionId":"mel","quantity":1}],"quantity":1}"""

        val group = order(item, expectedTotal = 2500).json(expectedStatus = 201)["items"][0]["groups"][0]

        assertEquals(listOf(1, 0), listOf(group["includedQuantity"].asInt(), group["charge"].asInt()))
    }

    @Test
    fun `changing and deleting what was sold does not change the order`() {
        val order = order(largePancake(), expectedTotal = 5800, delivery = "centro").json(expectedStatus = 201)

        manage(HttpMethod.PUT, "products/$pancake", """{"version":1,"product":${productWith(price = 9900, name = "Crepe")}}""").expectStatus().isOk
        serve("""{"mode":"FIXED","fee":900}""", version = 2)
        assertEquals(order, savedOrder())

        manage(HttpMethod.DELETE, "products/$pancake").expectStatus().isNoContent
        assertEquals(order, savedOrder())
    }

    @Test
    fun `a price that the customer sends is ignored`() {
        val tampered = largePancake().replace(""""quantity":2,"note"""", """"unitPrice":1,"price":1,"total":1,"quantity":2,"note"""")
        assertTrue("unitPrice" in tampered)

        val order = order(tampered, expectedTotal = 5400).json(expectedStatus = 201)
        assertEquals(listOf(2700, 5400), listOf(order["items"][0]["unitPrice"].asInt(), order["total"].asInt()))

        val problem = order(tampered, expectedTotal = 2).json(expectedStatus = 422)
        assertEquals(parse("""[{"code":"TOTAL_CHANGED","path":"expectedTotal","params":{"expected":2,"actual":5400}}]"""), problem["errors"])
        assertEquals(1, queue().size)
    }

    @Test
    fun `an option that sold out is refused`() {
        manage(HttpMethod.PUT, "menu/availability", """{"targets":[{"productId":"$pancake","groupId":"caldas","optionId":"mel"}],"available":false}""")
            .expectStatus().isNoContent

        val problem = order(largePancake(), expectedTotal = 5400).json(expectedStatus = 422)

        assertEquals(parse("""[{"code":"OPTION_UNAVAILABLE","path":"items[0].options.caldas.mel"}]"""), problem["errors"])
        assertEquals(emptyList<JsonNode>(), queue())
    }

    @Test
    fun `a delivery keeps the address, with the name and the fee of the neighborhood of the store`() {
        val order = order(largePancake(), expectedTotal = 5800, delivery = "centro").json(expectedStatus = 201)

        assertEquals(
            parse("""{"street":"Rua das Acácias","number":"s/n","complement":null,"neighborhood":"Centro","reference":"portão azul"}"""),
            order["address"],
        )
        assertEquals(listOf(400, 5800), listOf(order["deliveryFee"].asInt(), order["total"].asInt()))
        assertEquals(order, savedOrder())
    }

    @Test
    fun `with a single fee, the neighborhood is the one that the customer typed`() {
        serve("""{"mode":"FIXED","fee":500}""", version = 2)

        val order = order(largePancake(), expectedTotal = 5900, delivery = "centro").json(expectedStatus = 201)

        assertEquals("Vila Nova", order["address"]["neighborhood"].asString())
    }

    @Test
    fun `a delivery without an address is refused`() {
        val missing = order(largePancake(), expectedTotal = 5800, delivery = "centro", address = "null")
        val blank = order(largePancake(), expectedTotal = 5800, delivery = "centro", address = """{"street":" ","number":""}""")

        assertEquals(listOf("address"), invalidFieldsOf(missing))
        assertEquals(listOf("address.number", "address.street"), invalidFieldsOf(blank))
        assertEquals(emptyList<JsonNode>(), queue())
    }

    @Test
    fun `a neighborhood of another store is not served`() {
        val (otherStore, otherOwner) = openOtherStore()
        val settings = fulfillment(byNeighborhood(area("porto", "Porto", 0)))
        manage(HttpMethod.PUT, "fulfillment", """{"version":1,"fulfillment":$settings}""", otherStore, otherOwner).expectStatus().isOk

        val problem = order(largePancake(), expectedTotal = 5400, delivery = "porto").json(expectedStatus = 422)

        assertEquals(parse("""[{"code":"NEIGHBORHOOD_NOT_SERVED","path":"neighborhoodId"}]"""), problem["errors"])
        assertEquals(emptyList<JsonNode>(), queue())
    }

    @Test
    fun `a pickup does not keep the address that came with it`() {
        val order = order(largePancake(), expectedTotal = 5400, address = HOME).json(expectedStatus = 201)

        assertTrue(order["address"].isNull)
        assertTrue(savedOrder()["address"].isNull)
    }

    @Test
    fun `texts above the limit are refused`() {
        val long = "a".repeat(201)
        val address = """{"street":"$long","number":"$long","complement":"$long","neighborhood":"$long","reference":"$long"}"""

        val answer = order(largePancake(note = long), expectedTotal = 5800, delivery = "centro", address = address)

        val fields = listOf("complement", "neighborhood", "number", "reference", "street").map { "address.$it" }
        assertEquals(fields + "items[0].note", invalidFieldsOf(answer))
    }

    private fun largePancake(note: String = "") = """
        {"productId":"$pancake","variantId":"g","options":[{"groupId":"caldas","optionId":"doce-de-leite","quantity":1},
         {"groupId":"caldas","optionId":"mel","quantity":1},{"groupId":"caldas","optionId":"mel","quantity":1}],"quantity":2,"note":"$note"}
    """

    private fun serve(delivery: String, version: Int) {
        val settings = fulfillment(delivery, pickupEnabled = true)
        manage(HttpMethod.PUT, "fulfillment", """{"version":$version,"fulfillment":$settings}""").expectStatus().isOk
    }

    private fun order(item: String, expectedTotal: Long, delivery: String? = null, address: String = HOME): RestTestClient.ResponseSpec = post(
        "/stores/$store/orders",
        """
        {"items":[$item],"fulfillment":"${if (delivery == null) "PICKUP" else "DELIVERY"}","neighborhoodId":${delivery?.let { "\"$it\"" }},
         "address":$address,"payment":{"method":"CARD"},"expectedTotal":$expectedTotal,
         "customer":{"name":"Marina Teste","phone":"+5511900000000"}}
        """,
    )

    private fun invalidFieldsOf(answer: RestTestClient.ResponseSpec): List<String> {
        val problem = answer.json(expectedStatus = 400)
        assertEquals("VALIDATION_FAILED", problem["code"].asString())
        return problem["errors"].values().map { it["path"].asString() }.sorted()
    }

    private fun queue(): List<JsonNode> = manage(HttpMethod.GET, "queue").json(expectedStatus = 200)["orders"].values().toList()

    private fun savedOrder(): JsonNode = queue().single()
}
