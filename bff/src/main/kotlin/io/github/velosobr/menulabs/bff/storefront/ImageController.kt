package io.github.velosobr.menulabs.bff.storefront

import io.github.velosobr.menulabs.bff.backend.BackendImageApi
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.time.Duration
import java.util.UUID

private const val UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"

private val webpType = MediaType("image", "webp")

@RestController
class ImageController(private val backendImageApi: BackendImageApi) {

    @GetMapping("/images/{imageId:$UUID_PATTERN}/{width:[0-9]{1,4}}.webp")
    fun getVersion(@PathVariable imageId: UUID, @PathVariable width: Int): ResponseEntity<ByteArray> {
        val content = backendImageApi.getVersion(imageId, width)
        return ResponseEntity.ok()
            .contentType(webpType)
            .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
            .header("X-Content-Type-Options", "nosniff")
            .body(content)
    }
}
