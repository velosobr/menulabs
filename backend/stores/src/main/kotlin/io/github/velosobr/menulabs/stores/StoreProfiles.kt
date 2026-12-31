package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreNames
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class StoreProfiles(
    private val storeTransactions: StoreTransactions,
    private val storeProfileRepository: StoreProfileRepository,
    private val storeLinkRepository: StoreLinkRepository,
) : StoreNames {

    fun findProfile(storeId: StoreId): StoreProfile? = storeTransactions.inStore(storeId) { storeProfileRepository.findProfile(storeId) }

    fun findProfileByLink(slug: String): StoreProfile? = storeLinkRepository.findStoreId(slug)?.let(::findProfile)

    override fun findStoreName(storeId: StoreId): String? = findProfile(storeId)?.name
}

internal fun storeNotFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
