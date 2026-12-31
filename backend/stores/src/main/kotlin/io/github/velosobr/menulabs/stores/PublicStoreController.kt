package io.github.velosobr.menulabs.stores

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class PublicStoreController(private val storeProfiles: StoreProfiles, private val storeResponses: StoreResponses) {

    /** An old link answers with the current one in the profile. */
    @GetMapping("/storefront/stores/{slug}")
    fun getPublicStore(@PathVariable slug: String): PublicStoreResponse =
        storeResponses.publicStoreOf(storeProfiles.findProfileByLink(slug) ?: throw storeNotFound())
}
