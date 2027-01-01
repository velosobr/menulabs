package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.backend.BackendOrderApi
import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.store.storeNotFound
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/storefront/stores/{slug}")
class StorefrontOrderController(private val stores: Stores, private val backendOrderApi: BackendOrderApi) {

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    fun placeOrder(
        @PathVariable slug: String,
        @RequestHeader("Idempotency-Key") idempotencyKey: UUID,
        @RequestBody request: PlaceOrderRequest,
    ): TrackedOrderResponse {
        val store = stores.findBySlug(slug) ?: throw storeNotFound()
        return backendOrderApi.placeOrder(store.id, idempotencyKey, request.toBackendRequest()).toTrackedOrder(store)
    }
}
