package io.github.velosobr.menulabs.app.orders

import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

class FakeAlertSound(private val apps: Int = 1) : AlertSound {

    private val playing = AtomicInteger()
    private val started = AtomicInteger()

    val plays get() = started.get()
    val isPlaying get() = playing.get() > 0

    override suspend fun play() {
        started.incrementAndGet()
        check(playing.incrementAndGet() <= apps) { "Two sounds at the same time" }
        try {
            delay(1_500.milliseconds)
        } finally {
            playing.decrementAndGet()
        }
    }
}
