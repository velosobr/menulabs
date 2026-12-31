package io.github.velosobr.menulabs.bff.backend

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.task.support.ContextPropagatingTaskDecorator
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import tools.jackson.databind.json.JsonMapper
import java.io.InputStream
import java.net.http.HttpClient
import java.net.http.HttpTimeoutException
import java.time.Duration
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

private const val OPEN_SECONDS = 5L
private const val MAX_SILENCE_SECONDS = 10L
private const val BUFFERED_MESSAGES = 16
private const val ORDER_CHANGE = "order-change"

@Component
class BackendOrderStreams(
    restClientBuilder: RestClient.Builder,
    @Value("\${menulabs.backend.url}") url: String,
    private val jsonMapper: JsonMapper,
) {

    // The read timeout of Spring limits the whole response, so this client has none.
    private val restClient = restClientBuilder
        .baseUrl(url)
        .requestFactory(JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build()))
        .build()

    fun openStream(authorization: String, storeId: String, after: String): BackendOrderStream =
        BackendOrderStream(jsonMapper) { read ->
            restClient.get()
                .uri("/stores/{storeId}/order-changes/stream?after={after}", storeId, after)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange { _, response ->
                    if (response.statusCode.isError) throw response.createException()
                    response.body.use(read)
                }
        }.apply { open() }
}

sealed interface StreamMessage {

    data class Change(val change: BackendChange) : StreamMessage

    data object StillAlive : StreamMessage

    data object End : StreamMessage
}

class BackendOrderStream(
    private val jsonMapper: JsonMapper,
    private val connect: (read: (InputStream) -> Unit) -> Unit,
) : AutoCloseable {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val opened = CompletableFuture<Unit>()
    private val messages = ArrayBlockingQueue<StreamMessage>(BUFFERED_MESSAGES)
    private val reader = Thread.ofVirtual().name("backend-order-stream").unstarted(ContextPropagatingTaskDecorator().decorate(::run))

    @Volatile
    private var ended = false

    @Volatile
    var closed = false
        private set

    fun nextMessage(): StreamMessage {
        val maxWait = if (ended) 0 else MAX_SILENCE_SECONDS
        return messages.poll(maxWait, TimeUnit.SECONDS) ?: StreamMessage.End
    }

    override fun close() {
        closed = true
        reader.interrupt()
    }

    internal fun open() {
        reader.start()
        try {
            opened.get(OPEN_SECONDS, TimeUnit.SECONDS)
        } catch (ex: ExecutionException) {
            throw ex.cause ?: ex
        } catch (_: TimeoutException) {
            close()
            throw ResourceAccessException("The backend did not open the stream", HttpTimeoutException("No answer"))
        }
    }

    private fun run() {
        try {
            connect { body ->
                opened.complete(Unit)
                readMessages(body)
            }
        } catch (ex: Exception) {
            // The messages of these exceptions may carry the order.
            if (!opened.completeExceptionally(ex) && !closed) logger.warn("Backend order stream interrupted by {}", ex.javaClass.simpleName)
        } finally {
            ended = true
            messages.offer(StreamMessage.End)
        }
    }

    private fun readMessages(body: InputStream) {
        var event = ""
        var data = ""
        body.bufferedReader().forEachLine { line ->
            when {
                line.startsWith(":") -> messages.put(StreamMessage.StillAlive)
                line.startsWith("event:") -> event = line.removePrefix("event:")
                line.startsWith("data:") -> data += line.removePrefix("data:")
                line.isEmpty() -> {
                    if (event == ORDER_CHANGE) messages.put(StreamMessage.Change(jsonMapper.readValue(data, BackendChange::class.java)))
                    event = ""
                    data = ""
                }
            }
        }
    }
}
