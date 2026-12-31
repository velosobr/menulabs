package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import java.awt.image.BufferedImage
import java.time.Duration
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

private const val MAX_CONCURRENT_IMAGES = 2
private const val MAX_BYTES_PER_PIXEL_OF_WIDTH = 120

private val smallerWidths = listOf(320, 640, 960)
private val qualities = listOf(0.75f, 0.60f, 0.45f)

internal const val LARGEST_WIDTH = 1280

class ImageVersion(val width: Int, val height: Int, val content: ByteArray)

@Component
class ImageProcessor(private val maxWait: Duration = Duration.ofSeconds(3)) {

    private val slots = Semaphore(MAX_CONCURRENT_IMAGES, true)

    fun createVersions(uploaded: ByteArray): List<ImageVersion> = inSlot {
        val largest = readImage(uploaded)
        (smallerWidths.filter { it < largest.width } + largest.width).map { width -> createVersion(largest, width) }
    }

    internal fun <T> inSlot(block: () -> T): T {
        if (!slots.tryAcquire(maxWait.toMillis(), TimeUnit.MILLISECONDS)) {
            throw ProblemException(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE")
        }
        try {
            return block()
        } finally {
            slots.release()
        }
    }

    private fun createVersion(largest: BufferedImage, width: Int): ImageVersion {
        val image = largest.scaledTo(width, heightFor(width, largest.width, largest.height))
        val attempts = qualities.asSequence().map { encodeWebp(image, it) }
        val content = attempts.firstOrNull { it.size <= width * MAX_BYTES_PER_PIXEL_OF_WIDTH } ?: attempts.last()
        return ImageVersion(image.width, image.height, content)
    }
}
