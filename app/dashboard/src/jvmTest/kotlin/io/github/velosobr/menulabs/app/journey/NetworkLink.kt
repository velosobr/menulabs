package io.github.velosobr.menulabs.app.journey

import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

private const val BUFFER_BYTES = 64 * 1024
private val bearerToken = Regex("Bearer ([^\r\n]+)")

/** The network between the app and the server, which can go down and spoil the access tokens. */
class NetworkLink(private val target: URI) : AutoCloseable {

    private val server = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
    private val sockets = ConcurrentHashMap.newKeySet<Socket>()

    private val seenTokens = CopyOnWriteArrayList<String>()
    private val expiredTokens = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var isDown = false

    val url = "http://127.0.0.1:${server.localPort}"

    init {
        thread(isDaemon = true) {
            whileConnected { while (true) accept(server.accept()) }
        }
    }

    val accessTokens: List<String> get() = seenTokens.distinct()

    /** The server refuses the tokens used until now, as it does after 15 minutes. */
    fun expireTokens() {
        expiredTokens += seenTokens
    }

    fun goDown() {
        isDown = true
        sockets.forEach { it.close() }
        sockets.clear()
    }

    fun comeBack() {
        isDown = false
    }

    override fun close() {
        server.close()
        goDown()
    }

    private fun accept(client: Socket) {
        sockets += client
        if (isDown) return client.close()
        val upstream = Socket(target.host, target.port).also { sockets += it }
        forward(client, upstream, ::spoilExpiredTokens)
        forward(upstream, client) { it }
    }

    private fun spoilExpiredTokens(request: ByteArray): ByteArray = request.toString(Charsets.ISO_8859_1)
        .replace(bearerToken) { match ->
            val token = match.groupValues[1]
            seenTokens += token
            if (token in expiredTokens) "Bearer ${token.reversed()}" else match.value
        }
        .toByteArray(Charsets.ISO_8859_1)

    private fun forward(from: Socket, to: Socket, change: (ByteArray) -> ByteArray) {
        thread(isDaemon = true) {
            whileConnected {
                val buffer = ByteArray(BUFFER_BYTES)
                while (true) {
                    val length = from.getInputStream().read(buffer)
                    if (length < 0) break
                    to.getOutputStream().write(change(buffer.copyOf(length)))
                }
            }
            from.close()
            to.close()
        }
    }

    private fun whileConnected(block: () -> Unit) {
        try {
            block()
        } catch (_: IOException) {
        }
    }
}
