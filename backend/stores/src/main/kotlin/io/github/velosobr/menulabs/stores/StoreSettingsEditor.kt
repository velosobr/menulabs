package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

@Service
class StoreSettingsEditor(private val storeTransactions: StoreTransactions, private val storeSettingsRepository: StoreSettingsRepository) {

    fun changePause(storeId: StoreId, paused: Boolean) = storeTransactions.inStore(storeId) {
        storeSettingsRepository.updatePause(storeId, paused)
    }

    fun changeHours(storeId: StoreId, version: Int, hours: List<OpeningHours>) {
        val overlapping = overlappingHours(hours)
        if (overlapping.isNotEmpty()) throw invalidFields(overlapping.map { "hours[$it]" })
        storeTransactions.inStore(storeId) {
            if (!storeSettingsRepository.updateHours(storeId, version, hours)) throw editConflict()
        }
    }

    fun changeFulfillment(storeId: StoreId, version: Int, fulfillment: FulfillmentSettings) = storeTransactions.inStore(storeId) {
        if (!storeSettingsRepository.updateFulfillment(storeId, version, fulfillment)) throw editConflict()
    }
}
