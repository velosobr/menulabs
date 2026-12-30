package io.github.velosobr.menulabs.bff

import com.sun.net.httpserver.HttpExchange
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

class StubOrderFeed : (HttpExchange) -> Unit {

    private val changes = ConcurrentHashMap<String, CopyOnWriteArrayList<String>>()
    private val connections: MutableSet<Any> = ConcurrentHashMap.newKeySet()

    @Volatile
    var silent = false

    val openConnections: Int get() = connections.size

    fun placeOrder(storeId: String = sampleStore.id, change: (cursor: Int) -> String = ::backendChange) {
        val ofStore = changes.computeIfAbsent(storeId) { CopyOnWriteArrayList() }
        ofStore += change(ofStore.size + 1)
    }

    fun dropConnections() = connections.clear()

    override fun invoke(exchange: HttpExchange) {
        val storeId = exchange.requestURI.path.removePrefix("/stores/").substringBefore('/')
        var sent = exchange.requestURI.query.removePrefix("after=").toInt()
        val connection = Any()
        connections += connection
        try {
            exchange.responseHeaders.add("Content-Type", "text/event-stream")
            exchange.sendResponseHeaders(200, 0)
            exchange.send("retry:1000\n:connected\n\n")
            while (connection in connections) {
                changes[storeId].orEmpty().drop(sent).forEach { change ->
                    sent++
                    exchange.send("id:$sent\nevent:order-change\ndata:$change\n\n")
                }
                if (!silent) exchange.send(":waiting\n\n")
                Thread.sleep(50)
            }
        } catch (_: IOException) {
        } finally {
            connections -= connection
        }
    }

    private fun HttpExchange.send(text: String) {
        responseBody.write(text.toByteArray())
        responseBody.flush()
    }
}
