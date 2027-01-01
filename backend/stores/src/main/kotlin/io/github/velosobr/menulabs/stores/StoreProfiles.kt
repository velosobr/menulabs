package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreNames
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

@Service
class StoreProfiles(
    private val storeTransactions: StoreTransactions,
    private val storeProfileRepository: StoreProfileRepository,
) : StoreNames {

    fun findProfile(storeId: StoreId): StoreProfile? = storeTransactions.inStore(storeId) { storeProfileRepository.findProfile(storeId) }

    override fun findStoreName(storeId: StoreId): String? = findProfile(storeId)?.name
}
