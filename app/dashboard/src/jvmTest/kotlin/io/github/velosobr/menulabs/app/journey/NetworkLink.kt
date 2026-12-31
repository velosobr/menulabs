package io.github.velosobr.menulabs.app.journey

import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/** The network between the app and the server, which can go down. */
class NetworkLink(private val target: URI) : AutoCloseable {

    private val server = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
    private val sockets = ConcurrentHashMap.newKeySet<Socket>()

    @Volatile
    private var isDown = false

    val url = "http://127.0.0.1:${server.localPort}"

    init {
        thread(isDaemon = true) {
            whileConnected { while (true) accept(server.accept()) }
        }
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
        forward(client, upstream)
        forward(upstream, client)
    }

    private fun forward(from: Socket, to: Socket) {
        thread(isDaemon = true) {
            whileConnected { from.getInputStream().transferTo(to.getOutputStream()) }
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
