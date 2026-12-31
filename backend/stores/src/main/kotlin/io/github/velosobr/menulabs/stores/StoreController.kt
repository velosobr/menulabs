package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

internal const val SLUG_PATTERN = "^[a-z0-9]+(-[a-z0-9]+)*$"

data class CreateStoreRequest(
    @field:NotBlank @field:Size(max = 60) val name: String,
    @field:Pattern(regexp = SLUG_PATTERN) @field:Size(min = 3, max = 40) val slug: String,
)

@RestController
@RequestMapping("/stores")
class StoreController(
    private val storeRegistration: StoreRegistration,
    private val storeProfiles: StoreProfiles,
    private val storeResponses: StoreResponses,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createStore(account: Principal, @Valid @RequestBody request: CreateStoreRequest): StoreResponse =
        storeResponses.storeOf(storeRegistration.createStore(UUID.fromString(account.name), request.name, request.slug))

    @GetMapping("/{storeId}")
    fun getStore(@PathVariable storeId: UUID): StoreResponse {
        val profile = storeProfiles.findProfile(StoreId(storeId)) ?: throw ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
        return storeResponses.storeOf(profile)
    }
}
