package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendOrderStream
import io.github.velosobr.menulabs.bff.backend.BackendOrderStreams
import io.github.velosobr.menulabs.bff.backend.StreamMessage
import io.github.velosobr.menulabs.bff.store.Store
import org.slf4j.LoggerFactory
import org.springframework.context.event.ContextClosedEvent
import org.springframework.context.event.EventListener
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

private const val NO_TIMEOUT = 0L
private const val RECONNECT_MILLIS = 1000L

@Component
class OrderStreams(private val backendOrderStreams: BackendOrderStreams) {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val streams: MutableSet<BackendOrderStream> = ConcurrentHashMap.newKeySet()

    fun openStream(accessToken: AccessToken, store: Store, after: String): SseEmitter {
        val stream = backendOrderStreams.openStream(accessToken.authorization, store.id, after)
        val emitter = SseEmitter(NO_TIMEOUT)
        emitter.onCompletion { stream.close() }
        emitter.onError { stream.close() }
        streams += stream
        Thread.ofVirtual().name("order-stream").start { forward(store, stream, emitter) }
        return emitter
    }

    @EventListener(ContextClosedEvent::class)
    fun closeStreams() {
        streams.forEach { it.close() }
    }

    private fun forward(store: Store, stream: BackendOrderStream, emitter: SseEmitter) {
        try {
            emitter.send(SseEmitter.event().reconnectTime(RECONNECT_MILLIS).comment("connected"))
            while (true) {
                when (val message = stream.nextMessage()) {
                    is StreamMessage.Change -> emitter.send(message.change.toResponse(store).toEvent())
                    StreamMessage.StillAlive -> emitter.send(SseEmitter.event().comment("waiting"))
                    StreamMessage.End -> break
                }
            }
        } catch (_: IOException) {
            logger.debug("The client left the stream")
        } catch (ex: Exception) {
            if (!stream.closed) logger.error("Order stream interrupted by {}", ex.javaClass.simpleName)
        } finally {
            stream.close()
            streams -= stream
            complete(emitter)
        }
    }

    private fun complete(emitter: SseEmitter) {
        try {
            emitter.complete()
        } catch (_: IllegalStateException) {
            // Tomcat refuses to end an answer that it already ended because the client left.
            logger.debug("The stream had already ended")
        }
    }

    private fun OrderChangeResponse.toEvent() =
        SseEmitter.event().id(cursor).name("order-change").data(this, MediaType.APPLICATION_JSON)
}
