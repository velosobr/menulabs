package io.github.velosobr.menulabs.shared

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

private val coveredHere = setOf("catalog", "product-price")

private val coveredElsewhere = setOf("store-hours", "store-hours-validation", "store-brand", "store-monogram")

private val notCoveredYet = setOf("order-total", "order-next-states", "order-transitions", "payment-next-states")

private val mapper = jsonMapper {
    addModule(kotlinModule())
    enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
}

private data class ProductPriceInput(val productId: String, val variantId: String?, val options: List<SelectedOption>)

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

    @Test
    fun `every example file is covered or belongs to another module`() {
        val files = examples.listFiles { file -> file.extension == "json" }.orEmpty().map { it.nameWithoutExtension }.toSet()

        assertEquals(coveredHere + coveredElsewhere + notCoveredYet, files)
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
