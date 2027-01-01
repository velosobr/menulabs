package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.order.OrderRules
import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.common.order.StorePaymentMethods
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.OrderSettings
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class SettingsOrderRules(private val stores: Stores, private val storePaymentMethods: StorePaymentMethods) : StoreOrderRules {

    override fun findOrderRules(storeId: StoreId, at: Instant): OrderRules? = stores.findStore(storeId)?.let { store ->
        val fulfillment = store.settings.fulfillment
        OrderRules(
            currency = store.profile.currency,
            settings = OrderSettings(
                delivery = fulfillment.delivery,
                pickupEnabled = fulfillment.pickupEnabled,
                minimumOrder = fulfillment.minimumOrder,
                paymentMethods = storePaymentMethods.findPaymentMethods(storeId),
            ),
            availability = store.availabilityAt(at),
        )
    }
}
