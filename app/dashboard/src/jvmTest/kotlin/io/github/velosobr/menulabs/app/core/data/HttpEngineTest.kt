package io.github.velosobr.menulabs.app.core.data

import com.sun.net.httpserver.HttpServer
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.ktor.http.HttpMethod
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private val serverPatience = 200.milliseconds

class HttpEngineTest {

    private val writes = AtomicInteger()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)

    @BeforeEach
    fun setUp() {
        server.createContext("/api/read") { exchange ->
            exchange.sendResponseHeaders(200, 2)
            exchange.responseBody.use { it.write("{}".toByteArray()) }
        }
        server.createContext("/api/write") { exchange ->
            writes.incrementAndGet()
            exchange.close()
        }
        server.start()
    }

    @AfterEach
    fun tearDown() = server.stop(0)

    @Test
    fun `sends a write once when the connection drops`() = runBlocking {
        val client = createApiClient("http://localhost:${server.address.port}/api", "desktop/0.1.0", createHttpEngine())

        client.requestJson<Map<String, String>>("read")
        val result = client.requestJson<Map<String, String>>("write") { method = HttpMethod.Post }

        assertEquals(ApiResult.Failure(ApiError.NETWORK), result)
        assertEquals(1, writes.get())
    }

    @Test
    fun `a write works after the server closed the idle connection`() = runBlocking {
        ServerSocket(0, 50, InetAddress.getLoopbackAddress()).use { socket ->
            val requests = AtomicInteger()
            thread(isDaemon = true) { socket.answerAndCloseIdleConnections(requests) }
            val client = createApiClient("http://localhost:${socket.localPort}/api", "desktop/0.1.0", createHttpEngine())

            val results = List(3) {
                client.requestText("write") { method = HttpMethod.Put }.also { delay(serverPatience * 3) }
            }

            assertEquals(List(3) { ApiResult.Success("{}") }, results)
            assertEquals(3, requests.get())
        }
    }

    private fun ServerSocket.answerAndCloseIdleConnections(requests: AtomicInteger) {
        while (true) {
            val connection = accept()
            thread(isDaemon = true) {
                connection.soTimeout = serverPatience.inWholeMilliseconds.toInt()
                val reader = connection.getInputStream().bufferedReader()
                try {
                    while (reader.readLine() != null) {
                        while (reader.readLine().orEmpty().isNotEmpty()) Unit
                        requests.incrementAndGet()
                        connection.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\n{}".toByteArray())
                    }
                } catch (_: SocketTimeoutException) {
                } finally {
                    connection.close()
                }
            }
        }
    }
}
