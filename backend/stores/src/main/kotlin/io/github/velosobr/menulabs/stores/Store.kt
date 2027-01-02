package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreAvailability
import java.time.Instant
import java.time.ZoneId

data class Store(val profile: StoreProfile, val settings: StoreSettings) {

    fun availabilityAt(instant: Instant): StoreAvailability =
        availabilityAt(instant, ZoneId.of(profile.timeZone), settings.hours, settings.paused)
}

data class StoreSettings(
    val paused: Boolean,
    val hoursVersion: Int,
    val hours: List<OpeningHours>,
    val fulfillmentVersion: Int,
    val fulfillment: FulfillmentSettings,
    val paymentVersion: Int,
    val payment: PaymentSettings,
)
