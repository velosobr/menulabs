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
    private val storeProfiles: StoreProfiles,
    private val storeProfileEditor: StoreProfileEditor,
    private val storeResponses: StoreResponses,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createStore(account: Principal, @Valid @RequestBody request: CreateStoreRequest): StoreResponse =
        storeResponses.storeOf(storeRegistration.createStore(UUID.fromString(account.name), request.name, request.slug))

    @GetMapping("/{storeId}")
    fun getStore(@PathVariable storeId: UUID): StoreResponse {
        val profile = storeProfiles.findProfile(StoreId(storeId)) ?: throw storeNotFound()
        return storeResponses.storeOf(profile)
    }

    @PutMapping("/{storeId}/profile")
    fun updateProfile(@PathVariable storeId: UUID, @Valid @RequestBody request: UpdateProfileRequest): StoreResponse =
        storeResponses.storeOf(storeProfileEditor.changeProfile(StoreId(storeId), request.version, request.toChange()))
}
