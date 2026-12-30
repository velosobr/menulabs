package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.access.StoreAccess
import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID

@RestController
@RequestMapping("/stores/{storeId}")
class OrderFeedController(
    private val orderFeed: OrderFeed,
    private val orderStreams: OrderStreams,
    private val storeAccess: StoreAccess,
) {

    @GetMapping("/queue")
    fun getQueue(@PathVariable storeId: UUID): OrderQueueResponse = orderFeed.findQueue(StoreId(storeId)).toResponse()

    @GetMapping("/order-changes")
    fun getChanges(@PathVariable storeId: UUID, @RequestParam after: String): OrderChangesResponse =
        orderFeed.findChanges(StoreId(storeId), parseCursor(after)).toResponse()

    @GetMapping("/order-changes/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamChanges(
        @PathVariable storeId: UUID,
        @RequestParam(required = false) after: String?,
        @RequestHeader("Last-Event-ID", required = false) lastEventId: String?,
    ): SseEmitter {
        val cursor = lastEventId ?: after
            ?: throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", listOf(ApiError("INVALID_FIELD", "after")))
        return orderStreams.openStream(StoreId(storeId), parseCursor(cursor), storeAccess.ofCurrentCaller(StoreId(storeId)))
    }

    private fun parseCursor(cursor: String): Long = cursor.toLongOrNull() ?: throw cursorExpired()
}
