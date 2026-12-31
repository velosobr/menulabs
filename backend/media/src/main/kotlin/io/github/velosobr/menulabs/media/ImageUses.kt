package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.media.StoreImage
import io.github.velosobr.menulabs.common.media.StoreImageSource
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.media.UnknownImageException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ImageUses(
    private val storeTransactions: StoreTransactions,
    private val imageRepository: ImageRepository,
    private val imageAddresses: ImageAddresses,
) : StoreImages {

    override fun useImages(storeId: StoreId, usedBy: String, imageIds: Set<UUID>) = storeTransactions.inStore(storeId) {
        imageRepository.lockStore(storeId)
        val unknown = imageIds - imageRepository.findImages(storeId, imageIds)
        if (unknown.isNotEmpty()) throw UnknownImageException(unknown)
        imageRepository.replaceUses(storeId, usedBy, imageIds)
    }

    override fun findImages(storeId: StoreId, imageIds: Set<UUID>): Map<UUID, StoreImage> = storeTransactions.inStore(storeId) {
        imageRepository.findVersions(storeId, imageIds)
            .groupBy({ it.imageId }, { StoreImageSource(imageAddresses.urlOf(it.imageId, it.width), it.width, it.height) })
            .mapValues { (imageId, sources) -> StoreImage(imageId, sources) }
    }
}
