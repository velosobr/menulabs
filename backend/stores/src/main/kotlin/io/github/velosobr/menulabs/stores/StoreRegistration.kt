package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.access.StoreOwners
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.isReservedStoreSlug
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StoreRegistration(
    private val storeTransactions: StoreTransactions,
    private val storeLinkRepository: StoreLinkRepository,
    private val storeProfileRepository: StoreProfileRepository,
    private val storeOwners: StoreOwners,
) {

    fun createStore(ownerId: UUID, name: String, slug: String, storeId: StoreId = StoreId(UUID.randomUUID())): StoreProfile {
        val profile = StoreProfile(storeId, version = 1, name.trim(), slug, currency = "BRL", timeZone = "America/Sao_Paulo")
        return storeTransactions.inStore(storeId) {
            if (isReservedStoreSlug(slug) || !storeLinkRepository.insertLink(slug, storeId)) throw slugUnavailable()
            storeProfileRepository.insertProfile(profile)
            storeOwners.addOwner(storeId, ownerId)
            profile
        }
    }
}

internal fun slugUnavailable() = ProblemException(HttpStatus.CONFLICT, "SLUG_UNAVAILABLE")
