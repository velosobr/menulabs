package io.github.velosobr.menulabs.media

import com.sun.management.ThreadMXBean
import io.github.velosobr.menulabs.common.api.ProblemException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.awt.Color
import java.awt.Transparency
import java.awt.color.ColorSpace
import java.awt.color.ICC_Profile
import java.awt.image.BufferedImage
import java.awt.image.ComponentColorModel
import java.awt.image.DataBuffer
import java.lang.management.ManagementFactory
import java.nio.ByteOrder
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.random.Random

class ImageProcessorTest {

    private val processor = ImageProcessor()

    @ParameterizedTest
    @ValueSource(strings = ["jpeg", "png", "webp", "webp-lossless"])
    fun `a photo of each accepted format becomes four WebP versions`(format: String) {
        val versions = processor.createVersions(picture(4000, 3000).encoded(format))

        assertEquals(listOf(320 to 240, 640 to 480, 960 to 720, 1280 to 960), versions.map { it.width to it.height })
        versions.forEach { version ->
            assertEquals("RIFF", String(version.content, 0, 4))
            assertEquals("WEBP", String(version.content, 8, 4))
            assertEquals(version.width to version.height, read(version.content).run { width to height })
            assertSimilar(Color.ORANGE, version, x = 0.02, y = 0.02)
            assertSimilar(Color.BLUE, version, x = 0.98, y = 0.98)
        }
    }

    @ParameterizedTest
    @CsvSource("1280, 320 640 960 1280", "1000, 320 640 960 1000", "500, 320 500", "320, 320", "90, 90", "1, 1")
    fun `a small image is never enlarged`(width: Int, expected: String) {
        val versions = processor.createVersions(picture(width, 200).encoded("png"))

        assertEquals(expected.split(" ").map(String::toInt), versions.map { it.width })
    }

    @Test
    fun `a very narrow image keeps at least one pixel`() {
        assertEquals(listOf(1), processor.createVersions(picture(9000, 2).encoded("png")).map { it.height }.distinct())
        assertEquals(listOf(12_000), processor.createVersions(picture(2, 12_000).encoded("png")).map { it.height })
    }

    @ParameterizedTest
    @ValueSource(strings = ["<html><script>alert(1)</script></html>", "<svg xmlns='http://www.w3.org/2000/svg'/>", "%PDF-1.7", "", "RIFF"])
    fun `a file that is not an image is refused`(content: String) {
        assertRefused(content.toByteArray())
    }

    @ParameterizedTest
    @ValueSource(strings = ["gif", "bmp"])
    fun `an image of another format is refused`(format: String) {
        assertRefused(picture(40, 30).encoded(format))
    }

    @ParameterizedTest
    @ValueSource(strings = ["jpeg", "png", "webp"])
    fun `a file that only starts as an image is refused`(format: String) {
        val signature = picture(400, 300).encoded(format).copyOf(12)

        assertRefused(signature)
        assertRefused(signature + "<html><script>alert(1)</script></html>".repeat(50).toByteArray())
    }

    @Test
    fun `a file that ends too early does not keep the processor busy`() {
        val image = noise(2000, 1500).encoded("webp-lossless")

        assertTimeoutPreemptively(Duration.ofSeconds(5)) { listOf(40, 200, 2_000, 100_000).forEach { assertRefused(image.copyOf(it)) } }
    }

    @ParameterizedTest
    @ValueSource(strings = ["jpeg", "png", "webp", "webp-lossless"])
    fun `a damaged file is read or refused, and never fails in another way`(format: String) {
        val image = picture(60, 40).encoded(format)
        val random = Random(7)

        repeat(2_000) {
            val damaged = image.copyOf(random.nextInt(12, image.size + 1))
            repeat(random.nextInt(1, 6)) { damaged[random.nextInt(12, image.size).coerceAtMost(damaged.size - 1)] = random.nextInt().toByte() }
            try {
                readImage(damaged)
            } catch (refusal: ProblemException) {
                assertEquals("IMAGE_INVALID", refusal.code)
            }
        }
    }

    @Test
    fun `content hidden after the image does not survive`() {
        val versions = processor.createVersions(picture(400, 300).encoded("jpeg") + "<script>alert(1)</script>".toByteArray())

        assertTrue(versions.none { "script" in it.text() })
    }

    @ParameterizedTest
    @CsvSource("30000, 30000", "8193, 6144", "12001, 10", "10, 12001")
    fun `an image that expands when opened is refused by its header`(width: Int, height: Int) {
        val allocated = allocatedBytes { assertRefused(pngThatClaims(width, height)) }

        assertTrue(allocated < 20_000_000) { "Used $allocated bytes" }
    }

    @Test
    fun `an image with a side above the limit is refused, even with few pixels`() {
        assertRefused(picture(12_001, 2).encoded("png"))
        assertRefused(picture(2, 12_001).encoded("png"))
    }

    @Test
    fun `a photo at the limit is accepted without opening all of its pixels`() {
        val photo = picture(8192, 6144, BufferedImage.TYPE_3BYTE_BGR).encoded("jpeg")

        val allocated = allocatedBytes { assertEquals(4, processor.createVersions(photo).size) }

        assertTrue(allocated < 150_000_000) { "Used $allocated bytes" }
    }

    @Test
    fun `compressed metadata that expands is not opened`() {
        val image = pngWithExpandingText(megabytes = 300)

        val allocated = allocatedBytes { assertEquals(2, processor.createVersions(image).size) }

        assertTrue(allocated < 50_000_000) { "Used $allocated bytes" }
    }

    @ParameterizedTest
    @ValueSource(strings = ["BIG_ENDIAN", "LITTLE_ENDIAN"])
    fun `the place where the photo was taken does not survive`(byteOrder: String) {
        val order = if (byteOrder == "BIG_ENDIAN") ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
        val photo = picture(400, 300).encoded("jpeg").withPhoneMetadata(orientation = 1, order)
        val latitude = String(latitudeBytes(order), Charsets.ISO_8859_1)
        assertTrue(LOCATION in String(photo, Charsets.ISO_8859_1) && latitude in String(photo, Charsets.ISO_8859_1))

        val versions = processor.createVersions(photo)

        versions.forEach { version -> listOf(LOCATION, latitude, "Exif", "EXIF", "XMP ", "ICCP").forEach { assertFalse(it in version.text()) { it } } }
    }

    @ParameterizedTest
    @CsvSource(
        "1, 400, 300, ABOVE", "2, 400, 300, ABOVE", "3, 400, 300, BELOW", "4, 400, 300, BELOW",
        "5, 300, 400, LEFT", "6, 300, 400, RIGHT", "7, 300, 400, RIGHT", "8, 300, 400, LEFT",
    )
    fun `the photo is turned to the position in which it was taken`(orientation: Int, width: Int, height: Int, red: String) {
        listOf(ByteOrder.BIG_ENDIAN, ByteOrder.LITTLE_ENDIAN).forEach { order ->
            val largest = processor.createVersions(redAboveBlue(400, 300).encoded("jpeg").withPhoneMetadata(orientation, order)).last()

            assertEquals(width to height, largest.width to largest.height)
            val (x, y) = when (red) {
                "ABOVE" -> 0.5 to 0.1
                "BELOW" -> 0.5 to 0.9
                "LEFT" -> 0.1 to 0.5
                else -> 0.9 to 0.5
            }
            assertSimilar(Color.RED, largest, x, y)
            assertSimilar(Color.BLUE, largest, 1 - x, 1 - y)
        }
    }

    @Test
    fun `a photo with broken metadata is accepted as it is`() {
        val photo = picture(400, 300).encoded("jpeg")

        listOf("", "Exif", "Exif\u0000\u0000", "Exif\u0000\u0000MM", "Exif\u0000\u0000MM\u0000*\u007F\u007F\u007F\u007F").forEach { metadata ->
            val versions = processor.createVersions(photo.withSegment(0xE1, metadata.toByteArray()))
            assertEquals(400 to 300, versions.last().run { width to height })
        }
        assertEquals(400, processor.createVersions(photo.withPhoneMetadata(orientation = 9)).last().width)
    }

    @Test
    fun `transparency is kept`() {
        val logo = BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB).apply {
            val graphics = createGraphics()
            graphics.color = Color.RED
            graphics.fillRect(0, 0, 300, 600)
            graphics.dispose()
        }

        listOf("png", "webp").forEach { format ->
            processor.createVersions(logo.encoded(format)).forEach { version ->
                val result = read(version.content)
                assertEquals(255, Color(result.getRGB(version.width / 4, version.height / 2), true).alpha)
                assertEquals(0, Color(result.getRGB(version.width * 3 / 4, version.height / 2), true).alpha)
            }
        }
    }

    @Test
    fun `colors of another profile become the ones of the web`() {
        val dark = picture(400, 300).apply { setRGB(0, 0, 400, 300, IntArray(400 * 300) { Color(55, 55, 55).rgb }, 0, 400) }
        val profile = ICC_Profile.getInstance(ColorSpace.CS_LINEAR_RGB).data

        val versions = processor.createVersions(dark.encoded("jpeg").withSegment(0xE2, "ICC_PROFILE\u0000\u0001\u0001".toByteArray() + profile))

        assertSimilar(Color(128, 128, 128), versions.last(), 0.5, 0.5, tolerance = 6)
    }

    @Test
    fun `gray tones are kept, with and without transparency`() {
        val gray = ColorSpace.getInstance(ColorSpace.CS_GRAY)
        fun image(colorModel: ComponentColorModel, vararg pixel: Int): BufferedImage {
            val raster = colorModel.createCompatibleWritableRaster(400, 300)
            for (y in 0 until 300) for (x in 0 until 400) raster.setPixel(x, y, pixel)
            return BufferedImage(colorModel, raster, false, null)
        }
        val opaque = image(ComponentColorModel(gray, false, false, Transparency.OPAQUE, DataBuffer.TYPE_BYTE), 100)
        val withAlpha = image(ComponentColorModel(gray, true, false, Transparency.TRANSLUCENT, DataBuffer.TYPE_BYTE), 100, 255)
        val with16Bits = image(ComponentColorModel(gray, false, false, Transparency.OPAQUE, DataBuffer.TYPE_USHORT), 100 * 257)

        listOf(opaque.encoded("jpeg"), opaque.encoded("png"), withAlpha.encoded("png"), with16Bits.encoded("png")).forEach { image ->
            assertSimilar(Color(100, 100, 100), processor.createVersions(image).last(), 0.5, 0.5, tolerance = 6)
        }
    }

    @Test
    fun `a photo that is hard to compress loses quality to stay light`() {
        val simple = processor.createVersions(picture(1280, 960).encoded("png"))
        val hard = processor.createVersions(noise(1280, 960).encoded("png"))

        assertTrue(simple.all { it.content.size <= it.width * 120 })
        val atFullQuality = encodeWebp(noise(1280, 960), quality = 0.75f)
        assertArrayEquals(encodeWebp(noise(1280, 960), quality = 0.45f), hard.last().content)
        assertTrue(hard.last().content.size < atFullQuality.size)
    }

    @Test
    fun `two images are processed at a time, and the next one gives up after waiting`() {
        val busy = ImageProcessor(maxWait = Duration.ofMillis(100))
        val started = CountDownLatch(2)
        val release = CountDownLatch(1)
        val workers = List(2) {
            thread {
                busy.inSlot {
                    started.countDown()
                    release.await()
                }
            }
        }
        assertTrue(started.await(5, TimeUnit.SECONDS))

        val failure = assertThrows(ProblemException::class.java) { busy.createVersions(picture(10, 10).encoded("png")) }
        release.countDown()
        workers.forEach(Thread::join)

        assertEquals(503 to "SERVICE_UNAVAILABLE", failure.status.value() to failure.code)
        assertEquals(1, busy.createVersions(picture(10, 10).encoded("png")).size)
    }

    @Test
    fun `a refused image frees its place`() {
        repeat(3) { assertRefused(pngThatClaims(400, 300).copyOf(60)) }

        assertEquals(1, processor.createVersions(picture(10, 10).encoded("png")).size)
    }

    private fun assertRefused(content: ByteArray) {
        val failure = assertThrows(ProblemException::class.java) { ImageProcessor(maxWait = Duration.ZERO).createVersions(content) }
        assertEquals(422 to "IMAGE_INVALID", failure.status.value() to failure.code)
    }

    private fun assertSimilar(expected: Color, version: ImageVersion, x: Double, y: Double, tolerance: Int = 25) {
        val image = read(version.content)
        val actual = Color(image.getRGB((image.width * x).toInt(), (image.height * y).toInt()))
        val distance = maxOf(abs(expected.red - actual.red), abs(expected.green - actual.green), abs(expected.blue - actual.blue))
        assertTrue(distance <= tolerance) { "Expected $expected and found $actual" }
    }

    private fun ImageVersion.text() = String(content, Charsets.ISO_8859_1)

    private fun allocatedBytes(block: () -> Unit): Long {
        val threads = ManagementFactory.getThreadMXBean() as ThreadMXBean
        val before = threads.currentThreadAllocatedBytes
        block()
        return threads.currentThreadAllocatedBytes - before
    }
}
