package io.github.velosobr.menulabs.app.orders.data

import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineUnavailableException
import kotlin.time.Duration.Companion.microseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal class DesktopAlertSound(private val createClip: () -> Clip = AudioSystem::getClip) : AlertSound {

    override suspend fun play() = withContext(Dispatchers.IO) {
        val clip = openClip(readNewOrderSound()) ?: return@withContext
        try {
            clip.start()
            delay(clip.microsecondLength.microseconds)
        } finally {
            clip.close()
        }
    }

    private fun openClip(sound: ByteArray): Clip? = try {
        AudioSystem.getAudioInputStream(sound.inputStream()).use { input -> createClip().apply { open(input) } }
    } catch (_: LineUnavailableException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
