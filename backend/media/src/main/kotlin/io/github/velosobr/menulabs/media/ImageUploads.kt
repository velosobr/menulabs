package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.util.UUID

private const val MAX_IMAGES_PER_STORE = 300

class UploadedImage(val id: UUID, val versions: List<ImageVersion>)

@Service
class ImageUploads(
    private val storeTransactions: StoreTransactions,
    private val imageRepository: ImageRepository,
    private val imageProcessor: ImageProcessor,
    private val imageFiles: ImageFiles,
) {

    fun uploadImage(storeId: StoreId, uploaded: ByteArray): UploadedImage {
        storeTransactions.inStore(storeId) { requireRoom(storeId) }
        val image = UploadedImage(UUID.randomUUID(), imageProcessor.createVersions(uploaded))
        storeTransactions.inStore(storeId) {
            imageRepository.lockStore(storeId)
            requireRoom(storeId)
            imageRepository.insertImage(storeId, image.id, image.versions)
        }
        image.versions.forEach { imageFiles.saveVersion(image.id, it) }
        return image
    }

    private fun requireRoom(storeId: StoreId) {
        if (imageRepository.countImages(storeId) >= MAX_IMAGES_PER_STORE) {
            throw ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "IMAGE_LIMIT_REACHED")
        }
    }
}
