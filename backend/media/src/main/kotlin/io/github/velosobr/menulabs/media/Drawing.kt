package io.github.velosobr.menulabs.media

import java.awt.RenderingHints
import java.awt.color.ColorSpace
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.awt.image.IndexColorModel
import kotlin.math.roundToInt

internal fun heightFor(width: Int, sourceWidth: Int, sourceHeight: Int): Int =
    (sourceHeight.toDouble() * width / sourceWidth).roundToInt().coerceAtLeast(1)

/** Halves the image until it is near the size, because a single big step skips pixels. */
internal fun BufferedImage.scaledTo(width: Int, height: Int): BufferedImage {
    var current = this
    do {
        val nextWidth = maxOf(width, current.width / 2)
        val nextHeight = maxOf(height, current.height / 2)
        val step = AffineTransform.getScaleInstance(nextWidth.toDouble() / current.width, nextHeight.toDouble() / current.height)
        current = current.redrawn(nextWidth, nextHeight, step)
    } while (current.width != width || current.height != height)
    return current
}

internal fun BufferedImage.turnedTo(orientation: Orientation): BufferedImage {
    val right = width.toDouble()
    val bottom = height.toDouble()
    val transform = when (orientation) {
        Orientation.NORMAL -> return this
        Orientation.MIRRORED -> AffineTransform(-1.0, 0.0, 0.0, 1.0, right, 0.0)
        Orientation.UPSIDE_DOWN -> AffineTransform(-1.0, 0.0, 0.0, -1.0, right, bottom)
        Orientation.UPSIDE_DOWN_MIRRORED -> AffineTransform(1.0, 0.0, 0.0, -1.0, 0.0, bottom)
        Orientation.TURNED_LEFT_MIRRORED -> AffineTransform(0.0, 1.0, 1.0, 0.0, 0.0, 0.0)
        Orientation.TURNED_RIGHT -> AffineTransform(0.0, 1.0, -1.0, 0.0, bottom, 0.0)
        Orientation.TURNED_RIGHT_MIRRORED -> AffineTransform(0.0, -1.0, -1.0, 0.0, bottom, right)
        Orientation.TURNED_LEFT -> AffineTransform(0.0, -1.0, 1.0, 0.0, 0.0, right)
    }
    return if (orientation.swapsSides) redrawn(height, width, transform) else redrawn(width, height, transform)
}

/** Java brightens the gray of any image that is not of its own gray type. */
internal fun BufferedImage.withTrueGray(): BufferedImage {
    val isGray = colorModel !is IndexColorModel && colorModel.colorSpace.type == ColorSpace.TYPE_GRAY
    if (!isGray || type == BufferedImage.TYPE_BYTE_GRAY) return this
    val hasAlpha = colorModel.hasAlpha()
    val excessBits = colorModel.getComponentSize(0) - 8
    val result = BufferedImage(width, height, if (hasAlpha) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
    val row = IntArray(width * raster.numBands)
    for (y in 0 until height) {
        raster.getPixels(0, y, width, 1, row)
        for (x in 0 until width) {
            val gray = row[x * raster.numBands] shr excessBits
            val alpha = if (hasAlpha) row[x * raster.numBands + 1] shr excessBits else 255
            result.setRGB(x, y, (alpha shl 24) or (gray * 0x010101))
        }
    }
    return result
}

private fun BufferedImage.redrawn(width: Int, height: Int, transform: AffineTransform): BufferedImage {
    val type = if (colorModel.hasAlpha()) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB
    val result = BufferedImage(width, height, type)
    val graphics = result.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    graphics.drawImage(this, transform, null)
    graphics.dispose()
    return result
}
