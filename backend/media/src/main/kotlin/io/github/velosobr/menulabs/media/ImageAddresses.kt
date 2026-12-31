package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.store.StorefrontAddress
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class ImageAddresses(private val storefrontAddress: StorefrontAddress) {

    fun urlOf(imageId: UUID, width: Int): String = storefrontAddress.urlOf("images/$imageId/$width.webp")
}
