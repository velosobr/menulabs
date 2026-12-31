package io.github.velosobr.menulabs.media

import com.luciad.imageio.webp.WebPImageWriterSpi
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.IIOImage
import javax.imageio.ImageWriteParam
import javax.imageio.stream.MemoryCacheImageOutputStream

private val writers = WebPImageWriterSpi()

internal fun encodeWebp(image: BufferedImage, quality: Float): ByteArray {
    val writer = writers.createWriterInstance(null)
    try {
        val settings = writer.defaultWriteParam.apply {
            compressionMode = ImageWriteParam.MODE_EXPLICIT
            compressionType = "Lossy"
            compressionQuality = quality
        }
        val content = ByteArrayOutputStream()
        MemoryCacheImageOutputStream(content).use { stream ->
            writer.output = stream
            writer.write(null, IIOImage(image, null, null), settings)
        }
        return content.toByteArray()
    } finally {
        writer.dispose()
    }
}
