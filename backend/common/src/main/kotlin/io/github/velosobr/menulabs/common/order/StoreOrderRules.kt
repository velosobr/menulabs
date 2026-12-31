package io.github.velosobr.menulabs.common.order

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.OrderSettings

fun interface StoreOrderRules {
    fun findOrderRules(storeId: StoreId): OrderRules
}

data class OrderRules(val currency: String, val settings: OrderSettings)
