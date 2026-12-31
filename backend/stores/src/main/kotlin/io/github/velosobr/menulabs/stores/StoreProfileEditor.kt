package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.api.ruleViolation
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.media.UnknownImageException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.isReservedStoreSlug
import io.github.velosobr.menulabs.shared.parseBrandColor
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.util.UUID

private const val MAX_LINKS_PER_STORE = 5

data class ProfileChange(
    val name: String,
    val slug: String,
    val brandColor: String?,
    val logoId: UUID?,
    val coverId: UUID?,
    val whatsappPhone: String?,
)

@Service
class StoreProfileEditor(
    private val storeTransactions: StoreTransactions,
    private val storeProfileRepository: StoreProfileRepository,
    private val storeLinkRepository: StoreLinkRepository,
    private val storeImages: StoreImages,
) {

    fun changeProfile(storeId: StoreId, version: Int, change: ProfileChange): StoreProfile {
        val brandColor = change.brandColor?.let(::validColorOf)
        return storeTransactions.inStore(storeId) {
            val current = storeProfileRepository.findProfileForUpdate(storeId) ?: throw storeNotFound()
            if (current.version != version) throw ProblemException(HttpStatus.CONFLICT, "EDIT_CONFLICT")
            takeLink(storeId, change.slug)
            useImages(storeId, change)
            val changed = current.copy(
                version = version + 1,
                name = change.name.trim(),
                slug = change.slug,
                brandColor = brandColor,
                logoId = change.logoId,
                coverId = change.coverId,
                whatsappPhone = change.whatsappPhone,
            )
            storeProfileRepository.updateProfile(changed)
            changed
        }
    }

    private fun validColorOf(value: String): String = when (val color = parseBrandColor(value)) {
        is Validated.Valid -> color.value.hex
        is Validated.Invalid -> throw ruleViolation(color.errors)
    }

    private fun takeLink(storeId: StoreId, slug: String) {
        val links = storeLinkRepository.findLinks(storeId)
        if (slug in links) return
        if (isReservedStoreSlug(slug)) throw slugUnavailable()
        if (links.size >= MAX_LINKS_PER_STORE) throw ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "SLUG_LIMIT_REACHED")
        if (!storeLinkRepository.insertLink(slug, storeId)) throw slugUnavailable()
    }

    private fun useImages(storeId: StoreId, change: ProfileChange) {
        try {
            storeImages.useImages(storeId, "profile", setOfNotNull(change.logoId, change.coverId))
        } catch (failure: UnknownImageException) {
            val fields = mapOf("logoId" to change.logoId, "coverId" to change.coverId).filterValues { it in failure.imageIds }.keys
            throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", fields.map { ApiError("INVALID_FIELD", it) })
        }
    }
}
