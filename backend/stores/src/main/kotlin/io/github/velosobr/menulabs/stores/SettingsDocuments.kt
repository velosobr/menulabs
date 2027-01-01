package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.shared.DeliveryArea
import io.github.velosobr.menulabs.shared.DeliveryPricing
import io.github.velosobr.menulabs.shared.Money
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.time.DayOfWeek
import java.time.LocalTime

/** The JSON saved with each store. A new field needs a default value, because old stores do not have it. */
@Component
class SettingsDocuments(private val jsonMapper: JsonMapper) {

    fun writeHours(hours: List<OpeningHours>): String =
        jsonMapper.writeValueAsString(hours.map { StoredHours(it.day, it.opens.toString(), it.closes.toString()) })

    fun readHours(content: String): List<OpeningHours> =
        jsonMapper.readValue<List<StoredHours>>(content).map { OpeningHours(it.day, LocalTime.parse(it.opens), LocalTime.parse(it.closes)) }

    fun writeFulfillment(fulfillment: FulfillmentSettings): String = jsonMapper.writeValueAsString(fulfillment.toStored())

    fun readFulfillment(content: String): FulfillmentSettings = jsonMapper.readValue<StoredFulfillment>(content).toDomain()
}

private data class StoredHours(val day: DayOfWeek, val opens: String, val closes: String)

private data class StoredFulfillment(
    val fixedFee: Long? = null,
    val areas: List<StoredArea>? = null,
    val pickupEnabled: Boolean = false,
    val minimumOrder: Long = 0,
    val address: StoredAddress? = null,
)

private data class StoredArea(val id: String, val name: String, val fee: Long)

private data class StoredAddress(val street: String, val number: String, val neighborhood: String, val city: String, val state: String)

private fun FulfillmentSettings.toStored() = StoredFulfillment(
    fixedFee = (delivery as? DeliveryPricing.Fixed)?.fee?.minorUnits,
    areas = (delivery as? DeliveryPricing.ByNeighborhood)?.areas?.map { StoredArea(it.id, it.name, it.fee.minorUnits) },
    pickupEnabled = pickupEnabled,
    minimumOrder = minimumOrder.minorUnits,
    address = address?.let { StoredAddress(it.street, it.number, it.neighborhood, it.city, it.state) },
)

private fun StoredFulfillment.toDomain() = FulfillmentSettings(
    delivery = fixedFee?.let { DeliveryPricing.Fixed(Money(it)) }
        ?: areas?.let { stored -> DeliveryPricing.ByNeighborhood(stored.map { DeliveryArea(it.id, it.name, Money(it.fee)) }) },
    pickupEnabled = pickupEnabled,
    minimumOrder = Money(minimumOrder),
    address = address?.let { StoreAddress(it.street, it.number, it.neighborhood, it.city, it.state) },
)
