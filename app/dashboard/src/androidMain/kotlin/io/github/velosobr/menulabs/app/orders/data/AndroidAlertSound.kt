package io.github.velosobr.menulabs.app.orders.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val BYTES_PER_SAMPLE = 2

/** Uses the alarm volume, which the silent mode does not mute. */
internal class AndroidAlertSound : AlertSound {

    override suspend fun play() = withContext(Dispatchers.IO) {
        val sound = readNewOrderSound()
        val size = sound.size - SOUND_HEADER_BYTES
        val track = createTrack(size) ?: return@withContext
        try {
            track.write(sound, SOUND_HEADER_BYTES, size)
            if (track.state != AudioTrack.STATE_INITIALIZED) return@withContext
            track.play()
            delay((size.toDouble() / BYTES_PER_SAMPLE / SOUND_RATE).seconds)
        } finally {
            track.release()
        }
    }

    private fun createTrack(size: Int): AudioTrack? = try {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SOUND_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(size)
            .build()
    } catch (_: UnsupportedOperationException) {
        null
    }
}
