package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit

private val TIME_WITHOUT_USE: Duration = Duration.ofHours(24)

@Component
@EnableScheduling
class UnusedImageRemoval(
    private val storeTransactions: StoreTransactions,
    private val imageRepository: ImageRepository,
    private val imageFiles: ImageFiles,
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(initialDelay = 5, fixedDelay = 60, timeUnit = TimeUnit.MINUTES)
    fun removeUnusedImages() = removeUnusedImages(Instant.now())

    fun removeUnusedImages(now: Instant) {
        val removed = imageRepository.findStoresWithImages().sumOf { storeId ->
            markUnusedImages(storeId, now).count { imageId -> removeImage(storeId, imageId) }
        }
        if (removed > 0) logger.info("Removed {} images without use", removed)
    }

    private fun markUnusedImages(storeId: StoreId, now: Instant): List<UUID> = storeTransactions.inStore(storeId) {
        imageRepository.lockStore(storeId)
        imageRepository.markUnusedImages(storeId, unusedBefore = now - TIME_WITHOUT_USE)
        imageRepository.findMarkedImages(storeId)
    }

    private fun removeImage(storeId: StoreId, imageId: UUID): Boolean =
        try {
            imageFiles.deleteImage(imageId)
            storeTransactions.inStore(storeId) { imageRepository.deleteImage(storeId, imageId) }
            true
        } catch (failure: IOException) {
            logRetry(imageId, failure)
        } catch (failure: DataAccessException) {
            logRetry(imageId, failure)
        }

    private fun logRetry(imageId: UUID, failure: Exception): Boolean {
        logger.warn("Image {} was not removed. The next run tries again.", imageId, failure)
        return false
    }
}
