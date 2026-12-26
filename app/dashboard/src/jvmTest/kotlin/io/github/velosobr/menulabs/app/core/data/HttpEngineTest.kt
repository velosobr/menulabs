package io.github.velosobr.menulabs.app.core.data

import com.sun.net.httpserver.HttpServer
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.ktor.http.HttpMethod
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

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
}
