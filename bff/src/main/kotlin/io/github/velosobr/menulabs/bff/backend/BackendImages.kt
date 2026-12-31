package io.github.velosobr.menulabs.bff.backend

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.service.annotation.GetExchange
import java.util.UUID

interface BackendImageApi {

    @GetExchange("/images/{imageId}/{width}.webp")
    fun getVersion(@PathVariable imageId: UUID, @PathVariable width: Int): ByteArray
}
