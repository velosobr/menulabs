package io.github.velosobr.menulabs.media

import java.util.UUID

class ImageAddresses(private val publicUrl: String) {

    fun urlOf(imageId: UUID, width: Int): String = "$publicUrl/images/$imageId/$width.webp"
}
