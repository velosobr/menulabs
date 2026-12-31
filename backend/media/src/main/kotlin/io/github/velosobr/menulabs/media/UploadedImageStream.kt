package io.github.velosobr.menulabs.media

import java.io.ByteArrayInputStream
import javax.imageio.IIOException
import javax.imageio.stream.MemoryCacheImageInputStream

private const val MAX_READS_AFTER_END = 100

/** The WebP reader takes the end of the file as zeros, and could go on for hours. */
internal class UploadedImageStream(content: ByteArray) : MemoryCacheImageInputStream(ByteArrayInputStream(content)) {

    private var readsAfterEnd = 0

    override fun read(): Int = super.read().also(::countEnd)

    override fun read(target: ByteArray, offset: Int, length: Int): Int = super.read(target, offset, length).also(::countEnd)

    private fun countEnd(result: Int) {
        if (result == -1 && ++readsAfterEnd > MAX_READS_AFTER_END) throw IIOException("The file ends before the image")
    }
}
