package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendOrderApi
import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.invalidFields
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.store.storeNotFound
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

// TODO(bff-auth): check that the user may see the store, also while a stream stays open.
@RestController
@RequestMapping("/api/stores/{storeId}")
class OrderFeedController(
    private val stores: Stores,
    private val backendOrderApi: BackendOrderApi,
    private val orderStreams: OrderStreams,
) {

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

    @GetMapping("/order-changes/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamChanges(
        @PathVariable storeId: String,
        @RequestParam(required = false) after: String?,
        @RequestHeader("Last-Event-ID", required = false) lastEventId: String?,
    ): SseEmitter {
        val store = findStore(storeId)
        val cursor = lastEventId ?: after ?: throw ProblemException(invalidFields(listOf("after")))
        return orderStreams.openStream(store, cursor)
    }

    private fun findStore(storeId: String): Store = stores.findById(storeId) ?: throw storeNotFound()
}
