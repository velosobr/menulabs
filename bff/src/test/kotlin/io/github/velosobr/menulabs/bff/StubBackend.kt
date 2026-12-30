package io.github.velosobr.menulabs.bff

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors

class StubBackend : AutoCloseable {

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val executor = Executors.newVirtualThreadPerTaskExecutor()

    val url = "http://127.0.0.1:${server.address.port}"
    val requests = CopyOnWriteArrayList<ReceivedRequest>()

    @Volatile
    var answer: (HttpExchange) -> Unit = { it.respond(200) }

    init {
        server.executor = executor
        server.createContext("/") { exchange ->
            requests += ReceivedRequest(
                exchange.requestURI.path,
                exchange.requestURI.query,
                exchange.requestHeaders.toMap(),
                exchange.requestBody.readAllBytes().decodeToString(),
            )
            exchange.use { answer(it) }
        }
        server.start()
    }

    fun reset() {
        requests.clear()
        answer = { it.respond(200) }
    }

    override fun close() {
        server.stop(0)
        executor.shutdownNow()
    }
}

data class ReceivedRequest(val path: String, val query: String?, val headers: Map<String, List<String>>, val body: String)

fun HttpExchange.respond(status: Int, body: String = "", contentType: String = "application/json") {
    responseHeaders.add("Content-Type", contentType)
    sendResponseHeaders(status, if (body.isEmpty()) -1 else body.toByteArray().size.toLong())
    responseBody.write(body.toByteArray())
}
