package io.github.velosobr.menulabs.order

import io.github.velosobr.menulabs.common.order.OrderRules
import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.PaymentMethod
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(be-store-settings): replace with the hours, delivery and payment methods of each store.
@Configuration(proxyBeanMethods = false)
class TemporaryOrderRulesConfig {

    @Bean
    @Profile("local")
    fun pickupOnly() = StoreOrderRules { rulesWith(pickupEnabled = true, setOf(PaymentMethod.CASH, PaymentMethod.CARD)) }

    @Bean
    @Profile("!local")
    fun noOrders() = StoreOrderRules { rulesWith(pickupEnabled = false, paymentMethods = emptySet()) }

    private fun rulesWith(pickupEnabled: Boolean, paymentMethods: Set<PaymentMethod>) =
        OrderRules(currency = "BRL", OrderSettings(delivery = null, pickupEnabled, minimumOrder = Money.ZERO, paymentMethods))
}
