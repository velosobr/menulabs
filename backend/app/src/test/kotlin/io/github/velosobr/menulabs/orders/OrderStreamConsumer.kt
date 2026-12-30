package io.github.velosobr.menulabs.orders

import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse.BodyHandlers
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

data class ReceivedChange(val cursor: String, val data: String)

class OrderStreamConsumer(baseUrl: String, storeId: UUID, lastEventId: String, accessToken: String? = null) : AutoCloseable {

    private val http: HttpClient = HttpClient.newHttpClient()
    private val received = LinkedBlockingQueue<ReceivedChange>()
    private val ended = CountDownLatch(1)
    private val body: InputStream

    init {
        val request = HttpRequest.newBuilder(URI("$baseUrl/stores/$storeId/order-changes/stream"))
            .header("Accept", "text/event-stream")
            .header("Last-Event-ID", lastEventId)
            .apply { accessToken?.let { header("Authorization", "Bearer $it") } }
            .build()
        val response = http.send(request, BodyHandlers.ofInputStream())
        check(response.statusCode() == 200) { "Status ${response.statusCode()}" }
        body = response.body()
        Thread.startVirtualThread(::read)
    }

    fun nextChange(timeoutSeconds: Long = 5): ReceivedChange =
        checkNotNull(received.poll(timeoutSeconds, TimeUnit.SECONDS)) { "No change arrived in $timeoutSeconds seconds" }

    fun awaitEnd(timeoutSeconds: Long): Boolean = ended.await(timeoutSeconds, TimeUnit.SECONDS)

    override fun close() {
        body.close()
        http.shutdownNow()
    }

    private fun read() {
        try {
            var cursor = ""
            body.bufferedReader().forEachLine { line ->
                if (line.startsWith("id:")) cursor = line.removePrefix("id:")
                if (line.startsWith("data:")) received += ReceivedChange(cursor, line.removePrefix("data:"))
            }
        } catch (_: IOException) {
        } finally {
            ended.countDown()
        }
    }
}
