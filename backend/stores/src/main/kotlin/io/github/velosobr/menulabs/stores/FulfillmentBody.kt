package io.github.velosobr.menulabs.stores

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.github.velosobr.menulabs.shared.DeliveryArea
import io.github.velosobr.menulabs.shared.DeliveryPricing
import io.github.velosobr.menulabs.shared.Money
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

private const val ID_PATTERN = "^[A-Za-z0-9_-]{1,64}$"
private const val MAX_PRICE = 9_999_999L

data class UpdateFulfillmentRequest(@field:Min(1) val version: Int, @field:Valid val fulfillment: FulfillmentBody)

/** The same in the requests and in the answers. */
data class FulfillmentBody(
    @field:Valid val delivery: DeliveryBody?,
    val pickupEnabled: Boolean,
    @field:Min(0) @field:Max(MAX_PRICE) val minimumOrder: Long,
    @field:Valid val address: AddressBody?,
)

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "mode")
@JsonSubTypes(
    JsonSubTypes.Type(FixedDeliveryBody::class, name = "FIXED"),
    JsonSubTypes.Type(NeighborhoodDeliveryBody::class, name = "BY_NEIGHBORHOOD"),
)
sealed interface DeliveryBody

data class FixedDeliveryBody(@field:Min(0) @field:Max(MAX_PRICE) val fee: Long) : DeliveryBody

data class NeighborhoodDeliveryBody(@field:Valid @field:Size(min = 1, max = 200) val areas: List<DeliveryAreaBody>) : DeliveryBody

data class DeliveryAreaBody(
    @field:Pattern(regexp = ID_PATTERN) val id: String,
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:Min(0) @field:Max(MAX_PRICE) val fee: Long,
)

data class AddressBody(
    @field:NotBlank @field:Size(max = 120) val street: String,
    @field:NotBlank @field:Size(max = 20) val number: String,
    @field:NotBlank @field:Size(max = 80) val neighborhood: String,
    @field:NotBlank @field:Size(max = 80) val city: String,
    @field:NotBlank @field:Size(max = 40) val state: String,
)

internal fun FulfillmentBody.toSettings(): FulfillmentSettings {
    val inconsistent = inconsistentFields()
    if (inconsistent.isNotEmpty()) throw invalidFields(inconsistent.map { "fulfillment.$it" })
    return FulfillmentSettings(
        delivery = when (delivery) {
            null -> null
            is FixedDeliveryBody -> DeliveryPricing.Fixed(Money(delivery.fee))
            is NeighborhoodDeliveryBody -> DeliveryPricing.ByNeighborhood(delivery.areas.map { DeliveryArea(it.id, it.name.trim(), Money(it.fee)) })
        },
        pickupEnabled = pickupEnabled,
        minimumOrder = Money(minimumOrder),
        address = address?.let { StoreAddress(it.street.trim(), it.number.trim(), it.neighborhood.trim(), it.city.trim(), it.state.trim()) },
    )
}

private fun FulfillmentBody.inconsistentFields(): List<String> = buildList {
    if (pickupEnabled && address == null) add("address")
    if (delivery is NeighborhoodDeliveryBody) {
        addAll(repeated(delivery.areas.map { it.id }).map { "delivery.areas[$it].id" })
        addAll(repeated(delivery.areas.map { it.name.trim().lowercase() }).map { "delivery.areas[$it].name" })
    }
}

private fun repeated(values: List<String>): List<Int> = values.indices.filter { values.indexOf(values[it]) < it }

internal fun FulfillmentSettings.toBody() = FulfillmentBody(
    delivery = when (delivery) {
        null -> null
        is DeliveryPricing.Fixed -> FixedDeliveryBody(delivery.fee.minorUnits)
        is DeliveryPricing.ByNeighborhood -> NeighborhoodDeliveryBody(delivery.areas.map { DeliveryAreaBody(it.id, it.name, it.fee.minorUnits) })
    },
    pickupEnabled = pickupEnabled,
    minimumOrder = minimumOrder.minorUnits,
    address = address?.let { AddressBody(it.street, it.number, it.neighborhood, it.city, it.state) },
)
