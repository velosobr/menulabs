package io.github.velosobr.menulabs.shared

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.JsonNode
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.kotlinModule
import tools.jackson.module.kotlin.treeToValue
import java.io.File

private val examples = File(System.getProperty("menulabs.domain-examples"))

private val coveredHere =
    setOf("catalog", "product-price", "order-total", "order-next-states", "order-transitions", "payment-next-states") +
        setOf("store-brand", "store-monogram")

private val coveredElsewhere = setOf("store-hours", "store-hours-validation")

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "mode")
@JsonSubTypes(
    JsonSubTypes.Type(DeliveryPricing.Fixed::class, name = "FIXED"),
    JsonSubTypes.Type(DeliveryPricing.ByNeighborhood::class, name = "BY_NEIGHBORHOOD"),
)
private interface DeliveryPricingMixin

private val mapper = jsonMapper {
    addModule(kotlinModule())
    enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
    addMixIn(DeliveryPricing::class.java, DeliveryPricingMixin::class.java)
}

private data class ProductPriceInput(val productId: String, val variantId: String?, val options: List<SelectedOption>)

private data class ItemInput(
    val productId: String,
    val variantId: String?,
    val options: List<SelectedOption>,
    val quantity: Int,
)

private data class OrderTotalInput(
    val store: OrderSettings,
    val items: List<ItemInput>,
    val fulfillment: Fulfillment,
    val neighborhoodId: String?,
    val payment: PaymentChoice,
    val expectedTotal: Money?,
)

private data class OrderNextStatesInput(val from: OrderStatus, val fulfillment: Fulfillment)

private data class PaymentNextStatesInput(val from: PaymentStatus, val orderStatus: OrderStatus)

private data class PageSurfaces(val light: List<String>, val dark: List<String>)

private data class StoreBrandInput(val brandColor: String?, val surfaces: PageSurfaces)

private data class StoreMonogramInput(val storeName: String)

class DomainExamplesTest {

    private val products: Map<String, Product> =
        mapper.treeToValue<List<Product>>(read("catalog")["products"]).associateBy { it.id }

    @TestFactory
    fun `product-price`() = cases<ProductPriceInput>("product-price") { input ->
        priceProduct(products[input.productId], ProductSelection(input.variantId, input.options))
            .toJson { price ->
                mapOf(
                    "unitPrice" to price.unitPrice.minorUnits,
                    "groupCharges" to price.groupCharges.mapValues { (_, charge) -> charge.minorUnits },
                )
            }
    }

    @TestFactory
    fun `order-total`() = cases<OrderTotalInput>("order-total") { input ->
        val draft = OrderDraft(
            items = input.items.map { OrderDraftItem(it.productId, ProductSelection(it.variantId, it.options), it.quantity) },
            fulfillment = input.fulfillment,
            neighborhoodId = input.neighborhoodId,
            payment = input.payment,
            expectedTotal = input.expectedTotal,
        )
        priceOrder(draft, input.store, products).toJson { price ->
            buildMap {
                put("items", price.items.map { mapOf("unitPrice" to it.unitPrice.minorUnits, "total" to it.total.minorUnits) })
                put("subtotal", price.subtotal.minorUnits)
                put("deliveryFee", price.deliveryFee.minorUnits)
                put("total", price.total.minorUnits)
                price.change?.let { put("change", it.minorUnits) }
            }
        }
    }

    @TestFactory
    fun `order-next-states`() = cases<OrderNextStatesInput>("order-next-states") {
        mapOf("nextStates" to it.from.nextStatuses(it.fulfillment))
    }

    @TestFactory
    fun `order-transitions`() = cases<OrderStatusChange>("order-transitions") { change ->
        checkOrderStatusChange(change).toJson { mapOf("result" to it) }
    }

    @TestFactory
    fun `payment-next-states`() = cases<PaymentNextStatesInput>("payment-next-states") {
        mapOf("nextStates" to it.from.nextStatuses(it.orderStatus), "refundDue" to isRefundDue(it.from, it.orderStatus))
    }

    @TestFactory
    fun `store-brand`() = cases<StoreBrandInput>("store-brand") { input ->
        parseBrandColor(input.brandColor).toJson { color ->
            val button = color.button()
            mapOf(
                "button" to mapOf(
                    "background" to button.background.hex,
                    "text" to button.text.hex,
                    "pressedBackground" to button.pressedBackground.hex,
                ),
                "selectedBackground" to color.selectedBackground().hex,
                "light" to color.on(input.surfaces.light, ColorTheme.LIGHT),
                "dark" to color.on(input.surfaces.dark, ColorTheme.DARK),
            )
        }
    }

    @TestFactory
    fun `store-monogram`() = cases<StoreMonogramInput>("store-monogram") { mapOf("monogram" to monogramOf(it.storeName)) }

    private fun RgbColor.on(surfaces: List<String>, theme: ColorTheme): Map<String, String?> {
        val colors = surfaces.map { checkNotNull(RgbColor.parse(it)) }
        return mapOf("text" to textOn(colors, theme).hex, "buttonBorder" to buttonBorderOn(colors, theme)?.hex)
    }

    @Test
    fun `every example file is covered or belongs to another module`() {
        val files = examples.listFiles { file -> file.extension == "json" }.orEmpty().map { it.nameWithoutExtension }.toSet()

        assertEquals(coveredHere + coveredElsewhere, files)
    }

    private inline fun <reified T> cases(file: String, crossinline evaluate: (T) -> Any): List<DynamicTest> =
        read(file)["cases"].toList().map { case ->
            DynamicTest.dynamicTest(case["id"].asString()) {
                val actual = mapper.readTree(mapper.writeValueAsString(evaluate(mapper.treeToValue<T>(case["input"]))))
                assertEquals(normalized(case["expected"]), normalized(actual))
            }
        }

    private fun <T> Validated<T>.toJson(value: (T) -> Any): Any = when (this) {
        is Validated.Valid -> value(this.value)
        is Validated.Invalid -> mapOf(
            "errors" to errors.map { error ->
                buildMap {
                    put("code", error.code)
                    put("path", error.path)
                    if (error.params.isNotEmpty()) put("params", error.params)
                }
            },
        )
    }

    private fun normalized(node: JsonNode): Any =
        if (node.has("errors")) node["errors"].groupingBy { it }.eachCount() else node

    private fun read(name: String): JsonNode = mapper.readTree(examples.resolve("$name.json"))
}
