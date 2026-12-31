package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.shared.DeliveryPricing
import io.github.velosobr.menulabs.shared.Money

data class FulfillmentSettings(
    val delivery: DeliveryPricing? = null,
    val pickupEnabled: Boolean = false,
    val minimumOrder: Money = Money.ZERO,
    val address: StoreAddress? = null,
)

/** It may be the home of the owner, so its text shows nothing. */
class StoreAddress(val street: String, val number: String, val neighborhood: String, val city: String, val state: String)
