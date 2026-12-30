package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

private const val PAGE_SIZE = 100

@Service
class OrderFeed(
    private val storeTransactions: StoreTransactions,
    private val orderRepository: OrderRepository,
    private val orderChangeRepository: OrderChangeRepository,
) {

    fun findQueue(storeId: StoreId): OrderQueue = storeTransactions.inStore(storeId) {
        val cursor = orderChangeRepository.findLastSequence(storeId)
        OrderQueue(orderRepository.findOpenOrders(storeId), cursor)
    }

    fun findChanges(storeId: StoreId, after: Long): OrderChangePage = storeTransactions.inStore(storeId) {
        val last = orderChangeRepository.findLastSequence(storeId)
        val found = orderChangeRepository.findChangesAfter(storeId, after, limit = PAGE_SIZE + 1)
        val expected = if (after < last) after + 1 else null
        if (after !in 0..last || (expected != null && found.firstOrNull()?.sequence != expected)) throw cursorExpired()

        val page = found.take(PAGE_SIZE)
        val orders = orderRepository.findOrders(storeId, page.map { it.orderId }.toSet()).associateBy { it.id }
        OrderChangePage(page.map { OrderChange(it.sequence, orders.getValue(it.orderId)) }, hasMore = found.size > PAGE_SIZE)
    }
}

internal fun cursorExpired() = ProblemException(HttpStatus.GONE, "CURSOR_EXPIRED")
