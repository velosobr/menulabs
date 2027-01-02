package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.media.StoreImage
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StorefrontAddress
import io.github.velosobr.menulabs.shared.PaymentMethod
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.Instant
import java.util.UUID

data class StoreResponse(
    val id: UUID,
    val profile: StoreProfileResponse,
    val profileVersion: Int,
    val availability: StoreAvailability,
    val paused: Boolean,
    val hours: List<OpeningHoursResponse>,
    val hoursVersion: Int,
    val fulfillment: FulfillmentBody,
    val fulfillmentVersion: Int,
    val payment: PaymentBody,
    val paymentVersion: Int,
)

data class PublicStoreResponse(
    val id: UUID,
    val profile: StoreProfileResponse,
    val availability: StoreAvailability,
    val hours: List<OpeningHoursResponse>,
    val fulfillment: FulfillmentBody,
    val paymentMethods: Set<PaymentMethod>,
)

data class OpeningHoursResponse(val day: DayOfWeek, val opens: String, val closes: String)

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

    fun storeOf(store: Store) = StoreResponse(
        id = store.profile.storeId.value,
        profile = profileOf(store.profile),
        profileVersion = store.profile.version,
        availability = store.availabilityAt(Instant.now()),
        paused = store.settings.paused,
        hours = hoursOf(store),
        hoursVersion = store.settings.hoursVersion,
        fulfillment = store.settings.fulfillment.toBody(),
        fulfillmentVersion = store.settings.fulfillmentVersion,
        payment = store.settings.payment.toBody(),
        paymentVersion = store.settings.paymentVersion,
    )

    /** Without the Pix account, and without the address when the store has no pickup. */
    fun publicStoreOf(store: Store): PublicStoreResponse {
        val fulfillment = store.settings.fulfillment
        return PublicStoreResponse(
            id = store.profile.storeId.value,
            profile = profileOf(store.profile),
            availability = store.availabilityAt(Instant.now()),
            hours = hoursOf(store),
            fulfillment = fulfillment.copy(address = fulfillment.address.takeIf { fulfillment.pickupEnabled }).toBody(),
            paymentMethods = store.settings.payment.methods.toSortedSet(),
        )
    }

    private fun hoursOf(store: Store) = store.settings.hours.map { OpeningHoursResponse(it.day, it.opens.toString(), it.closes.toString()) }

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
