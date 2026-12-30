package io.github.velosobr.menulabs.app.core.data

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal sealed interface ServerSentEvent {
    data class Message(val event: String, val data: String) : ServerSentEvent
    data class RetryTime(val wait: Duration) : ServerSentEvent
    data object Comment : ServerSentEvent
}

internal class ServerSentEventParser {

    private var event = ""
    private val data = mutableListOf<String>()

    fun read(line: String): ServerSentEvent? {
        if (line.isEmpty()) return finishMessage()
        if (line.startsWith(":")) return ServerSentEvent.Comment
        val value = line.substringAfter(":", "").removePrefix(" ")
        when (line.substringBefore(":")) {
            "event" -> event = value
            "data" -> data += value
            "retry" -> return value.toLongOrNull()?.let { ServerSentEvent.RetryTime(it.milliseconds) }
        }
        return null
    }

    private fun finishMessage(): ServerSentEvent? {
        val message = ServerSentEvent.Message(event, data.joinToString("\n")).takeIf { data.isNotEmpty() }
        event = ""
        data.clear()
        return message
    }
}
