package io.github.velosobr.menulabs.common.media

import io.github.velosobr.menulabs.common.store.StoreId
import java.util.UUID

interface StoreImages {

    /**
     * Replaces the images of [usedBy], such as `profile` or `product:<id>`. An image without any use is removed after a day.
     * Call it in the transaction that saves the reference, also with no images when the owner is deleted.
     *
     * @throws UnknownImageException if the store does not have one of the images
     */
    fun useImages(storeId: StoreId, usedBy: String, imageIds: Set<UUID>)

    fun findImages(storeId: StoreId, imageIds: Set<UUID>): Map<UUID, StoreImage>
}

data class StoreImage(val id: UUID, val sources: List<StoreImageSource>)

/** From the smallest to the largest. */
data class StoreImageSource(val url: String, val width: Int, val height: Int)

class UnknownImageException(val imageIds: Set<UUID>) : RuntimeException("The store does not have this image")
