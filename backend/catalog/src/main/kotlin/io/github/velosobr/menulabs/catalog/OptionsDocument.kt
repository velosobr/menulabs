package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.shared.GroupOverride
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.ProductVariant
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue

/** The JSON saved with each product. A new field needs a default value, because old products do not have it. */
@Component
class OptionsDocument(private val jsonMapper: JsonMapper) {

    fun writeVariants(variants: List<ProductVariant>): String = jsonMapper.writeValueAsString(variants.map { it.toStored() })

    fun writeGroups(groups: List<OptionGroup>): String = jsonMapper.writeValueAsString(groups.map { it.toStored() })

    fun readVariants(content: String): List<ProductVariant> = jsonMapper.readValue<List<StoredVariant>>(content).map { it.toDomain() }

    fun readGroups(content: String): List<OptionGroup> = jsonMapper.readValue<List<StoredGroup>>(content).map { it.toDomain() }
}

private data class StoredVariant(
    val id: String,
    val name: String,
    val price: Long,
    val available: Boolean,
    val groupOverrides: Map<String, StoredOverride>,
)

private data class StoredOverride(val min: Int?, val max: Int?, val includedQuantity: Int?)

private data class StoredGroup(
    val id: String,
    val name: String,
    val min: Int,
    val max: Int,
    val includedQuantity: Int,
    val allowRepeat: Boolean,
    val options: List<StoredOption>,
)

private data class StoredOption(val id: String, val name: String, val price: Long, val available: Boolean)

private fun ProductVariant.toStored() = StoredVariant(
    id,
    name,
    price.minorUnits,
    available,
    groupOverrides.mapValues { (_, limits) -> StoredOverride(limits.min, limits.max, limits.includedQuantity) },
)

private fun StoredVariant.toDomain() = ProductVariant(
    id,
    name,
    Money(price),
    available,
    groupOverrides.mapValues { (_, limits) -> GroupOverride(limits.min, limits.max, limits.includedQuantity) },
)

private fun OptionGroup.toStored() = StoredGroup(
    id,
    name,
    min,
    max,
    includedQuantity,
    allowRepeat,
    options.map { StoredOption(it.id, it.name, it.price.minorUnits, it.available) },
)

private fun StoredGroup.toDomain() = OptionGroup(
    id,
    name,
    min,
    max,
    includedQuantity,
    allowRepeat,
    options.map { Option(it.id, it.name, Money(it.price), it.available) },
)
