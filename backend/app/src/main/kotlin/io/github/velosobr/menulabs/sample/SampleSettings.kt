package io.github.velosobr.menulabs.sample

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.stores.FulfillmentSettings
import io.github.velosobr.menulabs.stores.OpeningHours
import io.github.velosobr.menulabs.stores.PaymentSettings
import io.github.velosobr.menulabs.stores.StoreAddress
import io.github.velosobr.menulabs.stores.StoreSettingsEditor
import io.github.velosobr.menulabs.stores.StoreSettingsRepository
import io.github.velosobr.menulabs.stores.Stores
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.LocalTime

private const val NEVER_CHANGED = 1

/** The BFF shows the same address, from its TemporaryStoresConfig. */
@Component
@Profile("local")
class SampleSettings(
    private val stores: Stores,
    private val storeSettingsEditor: StoreSettingsEditor,
    private val storeSettingsRepository: StoreSettingsRepository,
    private val storeTransactions: StoreTransactions,
) {

    private val allWeek = DayOfWeek.entries.map { OpeningHours(it, LocalTime.MIDNIGHT, LocalTime.MIDNIGHT) }

    private val pickup = FulfillmentSettings(
        pickupEnabled = true,
        address = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP"),
    )

    private val paymentOnHandover = PaymentSettings(setOf(PaymentMethod.CASH, PaymentMethod.CARD))

    fun saveIfNeverChanged(storeId: StoreId) {
        val settings = checkNotNull(stores.findStore(storeId)).settings
        if (settings.hoursVersion == NEVER_CHANGED) storeSettingsEditor.changeHours(storeId, NEVER_CHANGED, allWeek)
        if (settings.fulfillmentVersion == NEVER_CHANGED) storeSettingsEditor.changeFulfillment(storeId, NEVER_CHANGED, pickup)
        storeTransactions.inStore(storeId) { storeSettingsRepository.updatePayment(storeId, NEVER_CHANGED, paymentOnHandover) }
    }
}
