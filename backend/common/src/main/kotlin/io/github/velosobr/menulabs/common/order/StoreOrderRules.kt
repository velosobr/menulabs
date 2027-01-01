package io.github.velosobr.menulabs.common.order

import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.OrderSettings
import java.time.Instant

fun interface StoreOrderRules {

    /** The rules of an order that arrives [at] this instant, or null when the store does not exist. */
    fun findOrderRules(storeId: StoreId, at: Instant): OrderRules?
}

data class OrderRules(val currency: String, val settings: OrderSettings, val availability: StoreAvailability)
