package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.media.StoreImage
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.store.StorefrontAddress
import org.springframework.stereotype.Component
import java.util.UUID

data class StoreResponse(val id: UUID, val profile: StoreProfileResponse, val profileVersion: Int)

data class PublicStoreResponse(val id: UUID, val profile: StoreProfileResponse)

data class StoreProfileResponse(
    val name: String,
    val slug: String,
    val url: String,
    val currency: String,
    val timeZone: String,
    val brandColor: String?,
    val logo: StoreImage?,
    val cover: StoreImage?,
    val whatsappPhone: String?,
)

@Component
class StoreResponses(private val storeImages: StoreImages, private val storefrontAddress: StorefrontAddress) {

    fun storeOf(profile: StoreProfile) = StoreResponse(profile.storeId.value, profileOf(profile), profile.version)

    fun publicStoreOf(profile: StoreProfile) = PublicStoreResponse(profile.storeId.value, profileOf(profile))

    private fun profileOf(profile: StoreProfile): StoreProfileResponse {
        val images = storeImages.findImages(profile.storeId, setOfNotNull(profile.logoId, profile.coverId))
        return StoreProfileResponse(
            name = profile.name,
            slug = profile.slug,
            url = storefrontAddress.urlOf(profile.slug),
            currency = profile.currency,
            timeZone = profile.timeZone,
            brandColor = profile.brandColor,
            logo = images[profile.logoId],
            cover = images[profile.coverId],
            whatsappPhone = profile.whatsappPhone,
        )
    }
}
