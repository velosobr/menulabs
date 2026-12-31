package io.github.velosobr.menulabs.media

import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus
import java.awt.image.BufferedImage
import java.io.IOException
import javax.imageio.IIOException
import javax.imageio.ImageIO
import javax.imageio.ImageReader
import kotlin.math.ceil
import kotlin.math.sqrt

private const val MAX_PIXELS = 8192L * 6144
private const val MAX_SIDE = 12_000
private const val MAX_OPENED_PIXELS = 16_000_000.0

private val webpReaders = WebPImageReaderSpi()

private enum class UploadFormat(private val signature: Regex, val createReader: () -> ImageReader) {
    JPEG(Regex("^\u00FF\u00D8\u00FF"), { ImageIO.getImageReadersByFormatName("jpeg").next() }),
    PNG(Regex("^\u0089PNG\r\n\u001A\n"), { ImageIO.getImageReadersByFormatName("png").next() }),
    WEBP(Regex("^RIFF[\\s\\S]{4}WEBP"), { webpReaders.createReaderInstance(null) }),
    ;

    companion object {
        fun of(content: ByteArray): UploadFormat? {
            val start = String(content, 0, minOf(content.size, 12), Charsets.ISO_8859_1)
            return entries.find { it.signature.containsMatchIn(start) }
        }
    }
}

/** Only the pixels, in the colors and in the position in which they are seen, with at most [LARGEST_WIDTH]. */
internal fun readImage(uploaded: ByteArray): BufferedImage {
    val format = UploadFormat.of(uploaded) ?: throw invalidImage()
    val orientation = if (format == UploadFormat.JPEG) orientationOf(uploaded) else Orientation.NORMAL
    val reader = format.createReader()
    return try {
        val opened = reader.open(uploaded)
        val width = if (orientation.swapsSides) opened.sourceHeight else opened.sourceWidth
        val height = if (orientation.swapsSides) opened.sourceWidth else opened.sourceHeight
        val largestWidth = minOf(width, LARGEST_WIDTH)
        val largestHeight = heightFor(largestWidth, width, height)
        val scaled = if (orientation.swapsSides) {
            opened.pixels.scaledTo(largestHeight, largestWidth)
        } else {
            opened.pixels.scaledTo(largestWidth, largestHeight)
        }
        scaled.turnedTo(orientation)
    } catch (_: IOException) {
        throw invalidImage()
    } catch (failure: RuntimeException) {
        // The readers answer a corrupted file with many kinds of exception.
        throw failure as? ProblemException ?: invalidImage()
    } finally {
        reader.dispose()
    }
}

private class OpenedImage(val pixels: BufferedImage, val sourceWidth: Int, val sourceHeight: Int)

private fun ImageReader.open(uploaded: ByteArray): OpenedImage {
    // Compressed metadata can take gigabytes when opened.
    setInput(UploadedImageStream(uploaded), true, true)
    val width = getWidth(0)
    val height = getHeight(0)
    if (width > MAX_SIDE || height > MAX_SIDE || width.toLong() * height > MAX_PIXELS) throw IIOException("Too many pixels")

    val step = stepFor(width, height)
    val pixels = read(0, defaultReadParam.apply { setSourceSubsampling(step, step, 0, 0) })
    return OpenedImage(pixels.withTrueGray(), width, height)
}

private fun stepFor(width: Int, height: Int): Int {
    val wanted = ceil(sqrt(width.toDouble() * height / MAX_OPENED_PIXELS)).toInt()
    return minOf(wanted, minOf(width, height) / LARGEST_WIDTH).coerceAtLeast(1)
}

private fun invalidImage() = ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "IMAGE_INVALID")
