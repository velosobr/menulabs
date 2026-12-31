package io.github.velosobr.menulabs.media

import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val START_OF_PIXELS = 0xDA
private const val METADATA_SEGMENT = 0xE1
private const val ORIENTATION_TAG = 0x0112
private const val IFD_ENTRY_BYTES = 12

private val exifHeader = "Exif\u0000\u0000".toByteArray()

/** Where the first row and the first column of the file are seen, in the order of the EXIF values, from 1 to 8. */
internal enum class Orientation(val swapsSides: Boolean) {
    NORMAL(false),
    MIRRORED(false),
    UPSIDE_DOWN(false),
    UPSIDE_DOWN_MIRRORED(false),
    TURNED_LEFT_MIRRORED(true),
    TURNED_RIGHT(true),
    TURNED_RIGHT_MIRRORED(true),
    TURNED_LEFT(true),
}

internal fun orientationOf(jpeg: ByteArray): Orientation =
    try {
        Orientation.entries.getOrNull(exifOrientation(ByteBuffer.wrap(jpeg)) - 1) ?: Orientation.NORMAL
    } catch (_: IndexOutOfBoundsException) {
        Orientation.NORMAL
    }

private fun exifOrientation(jpeg: ByteBuffer): Int {
    var position = 2
    while (jpeg.unsignedByte(position) == 0xFF && jpeg.unsignedByte(position + 1) != START_OF_PIXELS) {
        val length = jpeg.unsignedShort(position + 2)
        if (jpeg.unsignedByte(position + 1) == METADATA_SEGMENT && jpeg.hasExifAt(position + 4)) {
            return tiffOrientation(jpeg.slice(position + 4 + exifHeader.size, length - 2 - exifHeader.size))
        }
        position += 2 + length
    }
    return 0
}

private fun ByteBuffer.hasExifAt(position: Int): Boolean = exifHeader.indices.all { get(position + it) == exifHeader[it] }

private fun tiffOrientation(tiff: ByteBuffer): Int {
    tiff.order(if (tiff.get(0) == 'I'.code.toByte()) ByteOrder.LITTLE_ENDIAN else ByteOrder.BIG_ENDIAN)
    val directory = tiff.getInt(4)
    val entries = tiff.unsignedShort(directory)
    val entry = (0 until entries).map { directory + 2 + it * IFD_ENTRY_BYTES }.find { tiff.unsignedShort(it) == ORIENTATION_TAG }
    return entry?.let { tiff.unsignedShort(it + 8) } ?: 0
}

private fun ByteBuffer.unsignedByte(position: Int): Int = get(position).toInt() and 0xFF

private fun ByteBuffer.unsignedShort(position: Int): Int = getShort(position).toInt() and 0xFFFF
