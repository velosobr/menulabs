package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.Money
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue

/** The JSON saved with each order. A new field needs a default value, because old orders do not have it. */
@Component
class OrderDocuments(private val jsonMapper: JsonMapper) {

    fun writeGroups(groups: List<OrderItemGroup>): String = jsonMapper.writeValueAsString(groups.map { it.toStored() })

    fun readGroups(content: String): List<OrderItemGroup> = jsonMapper.readValue<List<StoredGroup>>(content).map { it.toDomain() }

    fun writeAddress(address: DeliveryAddress): String =
        jsonMapper.writeValueAsString(with(address) { StoredAddress(street, number, complement, neighborhood, reference) })

    fun readAddress(content: String): DeliveryAddress =
        with(jsonMapper.readValue<StoredAddress>(content)) { DeliveryAddress(street, number, complement, neighborhood, reference) }
}

private data class StoredGroup(val name: String, val includedQuantity: Int, val charge: Long, val options: List<StoredOption>)

private data class StoredOption(val name: String, val quantity: Int, val price: Long)

private data class StoredAddress(
    val street: String,
    val number: String,
    val complement: String?,
    val neighborhood: String?,
    val reference: String?,
)

private fun OrderItemGroup.toStored() =
    StoredGroup(name, includedQuantity, charge.minorUnits, options.map { StoredOption(it.name, it.quantity, it.price.minorUnits) })

private fun StoredGroup.toDomain() =
    OrderItemGroup(name, includedQuantity, Money(charge), options.map { OrderItemOption(it.name, it.quantity, Money(it.price)) })
