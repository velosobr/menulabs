package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

private const val SLUG_PATTERN = "^[a-z0-9]+(-[a-z0-9]+)*$"

private const val PHONE_PATTERN = """^\+[1-9][0-9]{7,14}$"""

data class CreateStoreRequest(
    @field:NotBlank @field:Size(max = 60) val name: String,
    @field:Pattern(regexp = SLUG_PATTERN) @field:Size(min = 3, max = 40) val slug: String,
)

data class UpdateProfileRequest(
    @field:Min(1) val version: Int,
    @field:NotBlank @field:Size(max = 60) val name: String,
    @field:Pattern(regexp = SLUG_PATTERN) @field:Size(min = 3, max = 40) val slug: String,
    val brandColor: String?,
    val logoId: UUID?,
    val coverId: UUID?,
    @field:Pattern(regexp = PHONE_PATTERN) val whatsappPhone: String?,
) {
    fun toChange() = ProfileChange(name, slug, brandColor, logoId, coverId, whatsappPhone)
}

@RestController
@RequestMapping("/stores")
class StoreController(
    private val storeRegistration: StoreRegistration,
    private val stores: Stores,
    private val storeProfileEditor: StoreProfileEditor,
    private val storeSettingsEditor: StoreSettingsEditor,
    private val storeResponses: StoreResponses,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createStore(account: Principal, @Valid @RequestBody request: CreateStoreRequest): StoreResponse =
        currentStore(storeRegistration.createStore(UUID.fromString(account.name), request.name, request.slug).storeId)

    @GetMapping("/{storeId}")
    fun getStore(@PathVariable storeId: UUID): StoreResponse = currentStore(StoreId(storeId))

    @PutMapping("/{storeId}/profile")
    fun updateProfile(@PathVariable storeId: UUID, @Valid @RequestBody request: UpdateProfileRequest): StoreResponse {
        storeProfileEditor.changeProfile(StoreId(storeId), request.version, request.toChange())
        return currentStore(StoreId(storeId))
    }

    @PutMapping("/{storeId}/hours")
    fun updateHours(@PathVariable storeId: UUID, @Valid @RequestBody request: UpdateHoursRequest): StoreResponse {
        storeSettingsEditor.changeHours(StoreId(storeId), request.version, request.hours.map { it.toOpeningHours() })
        return currentStore(StoreId(storeId))
    }

    @PutMapping("/{storeId}/pause")
    fun updatePause(@PathVariable storeId: UUID, @RequestBody request: UpdatePauseRequest): StoreResponse {
        storeSettingsEditor.changePause(StoreId(storeId), request.paused)
        return currentStore(StoreId(storeId))
    }

    @PutMapping("/{storeId}/fulfillment")
    fun updateFulfillment(@PathVariable storeId: UUID, @Valid @RequestBody request: UpdateFulfillmentRequest): StoreResponse {
        storeSettingsEditor.changeFulfillment(StoreId(storeId), request.version, request.fulfillment.toSettings())
        return currentStore(StoreId(storeId))
    }

    /** Changing `pix` needs a password typed in the last minutes. Changing only the methods does not. */
    @PutMapping("/{storeId}/payment")
    fun updatePayment(account: Principal, @PathVariable storeId: UUID, @Valid @RequestBody request: UpdatePaymentRequest): StoreResponse {
        storeSettingsEditor.changePayment(StoreId(storeId), request.version, request.payment.toSettings(), UUID.fromString(account.name))
        return currentStore(StoreId(storeId))
    }

    private fun currentStore(storeId: StoreId): StoreResponse = storeResponses.storeOf(stores.findStore(storeId) ?: throw storeNotFound())
}
