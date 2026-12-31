package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.http.CacheControl
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.time.Duration
import java.util.UUID

private const val UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"

private val webpType = MediaType("image", "webp")

@RestController
class ImageController(
    private val imageUploads: ImageUploads,
    private val imageFiles: ImageFiles,
    private val imageAddresses: ImageAddresses,
) {

    @PostMapping("/stores/{storeId}/images", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun uploadImage(@PathVariable storeId: UUID, @RequestPart file: MultipartFile): ImageResponse {
        val image = imageUploads.uploadImage(StoreId(storeId), file.bytes)
        return ImageResponse(
            id = image.id,
            sources = image.versions.map { ImageSourceResponse(imageAddresses.urlOf(image.id, it.width), it.width, it.height) },
        )
    }

    @GetMapping("/images/{imageId:$UUID_PATTERN}/{width:[0-9]{1,4}}.webp")
    fun getVersion(@PathVariable imageId: UUID, @PathVariable width: Int): ResponseEntity<ByteArray> {
        val content = imageFiles.findVersion(imageId, width) ?: throw ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
        return ResponseEntity.ok()
            .contentType(webpType)
            .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
            .body(content)
    }
}

data class ImageResponse(val id: UUID, val sources: List<ImageSourceResponse>)

data class ImageSourceResponse(val url: String, val width: Int, val height: Int)
