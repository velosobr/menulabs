package io.github.velosobr.menulabs.bff.storefront.page

import org.springframework.boot.test.context.TestComponent
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.time.Duration

/** Each product has its own address, even when two products share a photo. */
@TestComponent
@RestController
class SamplePhotosController {

    @GetMapping("/sample-photos/{name}/{copy}/{width}.webp")
    fun getPhoto(@PathVariable name: String, @PathVariable width: Int): ResponseEntity<Resource> = ResponseEntity.ok()
        .contentType(MediaType("image", "webp"))
        .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic())
        .body(ClassPathResource("sample-photos/$name-$width.webp"))
}
