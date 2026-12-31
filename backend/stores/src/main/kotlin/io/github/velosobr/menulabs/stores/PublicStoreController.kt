package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreBlocks
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class PublicStoreController(
    private val storeProfiles: StoreProfiles,
    private val storeBlocks: StoreBlocks,
    private val storeResponses: StoreResponses,
) {

    /** An old link answers with the current one in the profile. */
    @GetMapping("/storefront/stores/{slug}")
    fun getPublicStore(@PathVariable slug: String): PublicStoreResponse {
        val profile = storeProfiles.findProfileByLink(slug)?.takeUnless { storeBlocks.isBlocked(it.storeId) } ?: throw storeNotFound()
        return storeResponses.publicStoreOf(profile)
    }
}
