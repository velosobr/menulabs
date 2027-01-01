package io.github.velosobr.menulabs.app.orders.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The orders that someone opened on this device. */
class SeenOrders {

    private val _ids = MutableStateFlow(emptySet<String>())
    val ids = _ids.asStateFlow()

    fun add(orderId: String) = _ids.update { it + orderId }
}

/** From the one that waits the longest. */
internal fun List<Order>.waitingToBeSeen(seenIds: Set<String>): List<Order> =
    filter { it.status == OrderStatus.RECEIVED && it.id !in seenIds }.sortedBy { it.number }
