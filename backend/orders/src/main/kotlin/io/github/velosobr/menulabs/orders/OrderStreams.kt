package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.access.CallerAccess
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import org.slf4j.LoggerFactory
import org.springframework.context.event.ContextClosedEvent
import org.springframework.context.event.EventListener
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

private const val NO_TIMEOUT = 0L
private const val RECONNECT_MILLIS = 1000L
private const val MAX_WAIT_SECONDS = 3L

@Component
class OrderStreams(private val orderFeed: OrderFeed) {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val streams: MutableSet<OrderStream> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var stopping = false

    fun openStream(storeId: StoreId, after: Long, access: CallerAccess): SseEmitter {
        val stream = OrderStream(storeId, access)
        streams += stream
        val missed = try {
            orderFeed.findChanges(storeId, after)
        } catch (ex: Exception) {
            streams -= stream
            throw ex
        }
        Thread.ofVirtual().name("order-stream").start { follow(stream, after, missed) }
        return stream.emitter
    }

    @TransactionalEventListener
    fun wakeStreams(change: OrderChanged) {
        streams.filter { it.storeId == change.storeId }.forEach { it.wake() }
    }

    @EventListener(ContextClosedEvent::class)
    fun closeStreams() {
        stopping = true
        streams.forEach { it.wake() }
    }

    private fun follow(stream: OrderStream, after: Long, missed: OrderChangePage) {
        try {
            stream.emitter.send(SseEmitter.event().reconnectTime(RECONNECT_MILLIS).comment("connected"))
            var cursor = after
            var page = missed
            while (!stopping && !stream.closed && stream.access.isAllowed()) {
                page.changes.forEach { change ->
                    stream.sendChange(change)
                    cursor = change.cursor
                }
                if (!page.hasMore && !stream.awaitWake()) stream.emitter.send(SseEmitter.event().comment("waiting"))
                page = orderFeed.findChanges(stream.storeId, cursor)
            }
            stream.emitter.complete()
        } catch (_: IOException) {
            logger.debug("The client left the stream")
        } catch (_: ProblemException) {
            stream.emitter.complete()
        } catch (ex: Exception) {
            if (!stopping && !stream.closed) logger.error("Order stream interrupted", ex)
            stream.emitter.complete()
        } finally {
            streams -= stream
        }
    }
}

private class OrderStream(val storeId: StoreId, val access: CallerAccess) {

    val emitter = SseEmitter(NO_TIMEOUT)
    private val wakeUps = LinkedBlockingQueue<Unit>(1)

    @Volatile
    var closed = false
        private set

    init {
        emitter.onCompletion { close() }
        emitter.onError { close() }
    }

    fun wake() {
        wakeUps.offer(Unit)
    }

    fun awaitWake(): Boolean = wakeUps.poll(MAX_WAIT_SECONDS, TimeUnit.SECONDS) != null

    fun sendChange(change: OrderChange) = emitter.send(
        SseEmitter.event().id(change.cursor.toString()).name("order-change").data(change.toResponse(), MediaType.APPLICATION_JSON),
    )

    private fun close() {
        closed = true
        wake()
    }
}
