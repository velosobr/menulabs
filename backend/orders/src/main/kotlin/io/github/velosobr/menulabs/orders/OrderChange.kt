package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId

data class OrderChanged(val storeId: StoreId)

data class OrderChange(val cursor: Long, val order: Order)

data class OrderChangePage(val changes: List<OrderChange>, val hasMore: Boolean)

data class OrderQueue(val orders: List<Order>, val cursor: Long)
