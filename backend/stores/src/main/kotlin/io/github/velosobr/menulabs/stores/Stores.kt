package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

@Service
class Stores(
    private val storeTransactions: StoreTransactions,
    private val storeLinkRepository: StoreLinkRepository,
    private val storeProfileRepository: StoreProfileRepository,
    private val storeSettingsRepository: StoreSettingsRepository,
) {

    fun findStore(storeId: StoreId): Store? = storeTransactions.inStore(storeId) {
        storeProfileRepository.findProfile(storeId)?.let { Store(it, storeSettingsRepository.findSettings(storeId)) }
    }

    fun findStoreByLink(slug: String): Store? = storeLinkRepository.findStoreId(slug)?.let(::findStore)
}
