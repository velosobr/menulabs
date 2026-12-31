package io.github.velosobr.menulabs.media

import com.luciad.imageio.webp.WebPImageWriterSpi
import java.awt.Color
import java.awt.GradientPaint
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.random.Random

const val LOCATION = "place-where-the-photo-was-taken"

// 10 degrees, 15 minutes and 30 seconds, each one as a fraction.
private val LATITUDE = listOf(10, 1, 15, 1, 30, 1)

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

fun picture(width: Int, height: Int, type: Int = BufferedImage.TYPE_INT_RGB): BufferedImage = BufferedImage(width, height, type).apply {
    val graphics = createGraphics()
    graphics.paint = GradientPaint(0f, 0f, Color.ORANGE, width.toFloat(), height.toFloat(), Color.BLUE)
    graphics.fillRect(0, 0, width, height)
    graphics.dispose()
}

/** Red above and blue below, to tell which side is up. */
fun redAboveBlue(width: Int, height: Int): BufferedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB).apply {
    val graphics = createGraphics()
    graphics.color = Color.RED
    graphics.fillRect(0, 0, width, height / 2)
    graphics.color = Color.BLUE
    graphics.fillRect(0, height / 2, width, height - height / 2)
    graphics.dispose()
}

fun noise(width: Int, height: Int): BufferedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB).apply {
    val random = Random(1)
    setRGB(0, 0, width, height, IntArray(width * height) { random.nextInt() }, 0, width)
}

fun BufferedImage.encoded(format: String): ByteArray = ByteArrayOutputStream().also { output ->
    if (format.startsWith("webp")) {
        val writer = WebPImageWriterSpi().createWriterInstance(null)
        val settings = writer.defaultWriteParam.apply {
            compressionMode = ImageWriteParam.MODE_EXPLICIT
            compressionType = if (format == "webp-lossless") "Lossless" else "Lossy"
        }
        ImageIO.createImageOutputStream(output).use { stream ->
            writer.output = stream
            writer.write(null, IIOImage(this, null, null), settings)
        }
    } else {
        check(ImageIO.write(this, format, output))
    }
}.toByteArray()

fun read(content: ByteArray): BufferedImage = checkNotNull(ImageIO.read(content.inputStream()))

/** A JPEG as a phone writes it: the position, a text and the GPS coordinates are in the metadata. */
fun ByteArray.withPhoneMetadata(orientation: Int, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray {
    val text = LOCATION.toByteArray()
    val gpsDirectory = 8 + 2 + 3 * 12 + 4 + text.size
    val latitude = gpsDirectory + 2 + 2 * 12 + 4
    val tiff = ByteBuffer.allocate(latitude + LATITUDE.size * 4).order(byteOrder)
    tiff.put((if (byteOrder == ByteOrder.BIG_ENDIAN) "MM" else "II").toByteArray()).putShort(42).putInt(8)
    tiff.putShort(3)
    tiff.putShort(0x010E).putShort(2).putInt(text.size).putInt(gpsDirectory - text.size)
    tiff.putShort(0x0112).putShort(3).putInt(1).putShort(orientation.toShort()).putShort(0)
    tiff.putShort(0x8825.toShort()).putShort(4).putInt(1).putInt(gpsDirectory)
    tiff.putInt(0).put(text)
    tiff.putShort(2)
    tiff.putShort(1).putShort(2).putInt(2).put("S\u0000\u0000\u0000".toByteArray())
    tiff.putShort(2).putShort(5).putInt(3).putInt(latitude)
    tiff.putInt(0)
    LATITUDE.forEach(tiff::putInt)
    return withSegment(marker = 0xE1, "Exif\u0000\u0000".toByteArray() + tiff.array())
}

fun latitudeBytes(byteOrder: ByteOrder): ByteArray =
    ByteBuffer.allocate(LATITUDE.size * 4).order(byteOrder).also { buffer -> LATITUDE.forEach(buffer::putInt) }.array()

fun ByteArray.withSegment(marker: Int, data: ByteArray): ByteArray {
    val header = ByteBuffer.allocate(4).put(0xFF.toByte()).put(marker.toByte()).putShort((data.size + 2).toShort()).array()
    return copyOfRange(0, 2) + header + data + copyOfRange(2, size)
}

/** Says it has these dimensions, but carries almost nothing. */
fun pngThatClaims(width: Int, height: Int): ByteArray {
    val header = ByteBuffer.allocate(13).putInt(width).putInt(height).put(byteArrayOf(8, 2, 0, 0, 0)).array()
    return PNG_SIGNATURE + pngChunk("IHDR", header) + pngChunk("IDAT", deflated(1024)) + pngChunk("IEND", ByteArray(0))
}

fun pngWithExpandingText(megabytes: Int): ByteArray {
    val png = picture(400, 300).encoded("png")
    val text = pngChunk("zTXt", "Comment\u0000\u0000".toByteArray() + deflated(megabytes * 1024 * 1024))
    val headerEnd = PNG_SIGNATURE.size + 25
    return png.copyOfRange(0, headerEnd) + text + png.copyOfRange(headerEnd, png.size)
}

private fun deflated(size: Int): ByteArray = ByteArrayOutputStream().also { output ->
    DeflaterOutputStream(output, Deflater(Deflater.BEST_SPEED)).use { stream ->
        val block = ByteArray(1024 * 1024)
        var remaining = size
        while (remaining > 0) {
            stream.write(block, 0, minOf(block.size, remaining))
            remaining -= block.size
        }
    }
}.toByteArray()

private fun pngChunk(type: String, data: ByteArray): ByteArray = ByteArrayOutputStream().also { output ->
    val body = type.toByteArray() + data
    DataOutputStream(output).apply {
        writeInt(data.size)
        write(body)
        writeInt(CRC32().apply { update(body) }.value.toInt())
    }
}.toByteArray()
