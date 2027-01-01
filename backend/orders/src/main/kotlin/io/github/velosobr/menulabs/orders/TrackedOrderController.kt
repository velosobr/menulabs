package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreBlocks
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class TrackedOrderController(
    private val trackingCodeRepository: TrackingCodeRepository,
    private val storeBlocks: StoreBlocks,
    private val storeTransactions: StoreTransactions,
    private val orderRepository: OrderRepository,
) {

    @GetMapping("/storefront/orders/{trackingCode}")
    fun getTrackedOrder(@PathVariable trackingCode: String): TrackedOrderResponse {
        val storeId = trackingCodeRepository.findStoreId(trackingCode)?.takeUnless(storeBlocks::isBlocked) ?: throw orderNotFound()
        val order = storeTransactions.inStore(storeId) { orderRepository.findOrderByCode(storeId, trackingCode) } ?: throw orderNotFound()
        return order.toTrackedResponse(storeId)
    }

    private fun orderNotFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
}
