package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendOrderApi
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.store.storeNotFound
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

// TODO(bff-auth): check that the user may see the store.
@RestController
@RequestMapping("/api/stores/{storeId}")
class OrderFeedController(private val stores: Stores, private val backendOrderApi: BackendOrderApi) {

    @GetMapping("/queue")
    fun getQueue(@PathVariable storeId: String): OrderQueueResponse {
        val store = findStore(storeId)
        return backendOrderApi.getQueue(store.id).toResponse(store)
    }

    @GetMapping("/order-changes")
    fun getChanges(@PathVariable storeId: String, @RequestParam after: String): OrderChangesResponse {
        val store = findStore(storeId)
        return backendOrderApi.getChanges(store.id, after).toResponse(store)
    }

    private fun findStore(storeId: String): Store = stores.findById(storeId) ?: throw storeNotFound()
}
