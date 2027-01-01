package io.github.velosobr.menulabs.app.orders.data

import java.lang.reflect.Proxy
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineUnavailableException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DesktopAlertSoundTest {

    private val calls = mutableListOf<String>()

    @Test
    fun `the sound is what Android expects, and it is not silence`() = runBlocking<Unit> {
        val bytes = readNewOrderSound()
        val input = AudioSystem.getAudioInputStream(bytes.inputStream())

        assertTrue(input.format.matches(AudioFormat(SOUND_RATE.toFloat(), 16, 1, true, false))) { input.format.toString() }
        assertEquals(bytes.size - SOUND_HEADER_BYTES, input.frameLength.toInt() * 2)
        assertTrue(input.readAllBytes().toList().chunked(2).maxOf { (low, high) -> (high.toInt() shl 8) or (low.toInt() and 0xFF) } > 20_000)
    }

    @Test
    fun `plays to the end and frees the output`() = runBlocking {
        DesktopAlertSound(::clip).play()

        assertEquals(listOf("open", "start", "close"), calls)
    }

    @Test
    fun `stops at once when cancelled`() = runBlocking {
        val playing = launch(Dispatchers.Default) { DesktopAlertSound { clip(seconds = 60) }.play() }
        while ("start" !in calls) delay(10)

        assertTrue(measureTime { playing.cancelAndJoin() } < 1.seconds)
        assertEquals("close", calls.last())
    }

    @Test
    fun `a computer without a sound output stays quiet, without a failure`() = runBlocking {
        for (failure in listOf(LineUnavailableException(), IllegalArgumentException("No mixer"))) {
            DesktopAlertSound { throw failure }.play()
        }
    }

    private fun clip(seconds: Int = 0): Clip = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Clip::class.java)) { _, method, _ ->
        if (method.name == "getMicrosecondLength") {
            seconds * 1_000_000L
        } else {
            calls += method.name
            null
        }
    } as Clip
}
