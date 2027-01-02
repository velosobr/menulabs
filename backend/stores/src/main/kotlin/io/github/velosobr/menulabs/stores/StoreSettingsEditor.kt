package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.access.RecentPassword
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StoreSettingsEditor(
    private val storeTransactions: StoreTransactions,
    private val storeSettingsRepository: StoreSettingsRepository,
    private val pixChangeRepository: PixChangeRepository,
    private val recentPassword: RecentPassword,
) {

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

    /** A change of the Pix account needs a recent password and is recorded. */
    fun changePayment(storeId: StoreId, version: Int, payment: PaymentSettings, accountId: UUID) = storeTransactions.inStore(storeId) {
        val current = storeSettingsRepository.findSettingsForUpdate(storeId) ?: throw storeNotFound()
        if (current.paymentVersion != version) throw editConflict()
        val previousPix = current.payment.pix
        if (payment.pix != previousPix) {
            recentPassword.requireRecentPassword()
            pixChangeRepository.insertChange(storeId, version + 1, accountId, previousPix?.key, payment.pix?.key)
        }
        check(storeSettingsRepository.updatePayment(storeId, version, payment)) { "The settings changed while they were locked" }
    }
}
