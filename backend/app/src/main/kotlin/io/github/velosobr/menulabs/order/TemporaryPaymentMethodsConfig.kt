package io.github.velosobr.menulabs.order

import io.github.velosobr.menulabs.common.order.StorePaymentMethods
import io.github.velosobr.menulabs.shared.PaymentMethod
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(be-payments): replace with the payment methods and the Pix key of each store.
@Configuration(proxyBeanMethods = false)
class TemporaryPaymentMethodsConfig {

    @Bean
    @Profile("local")
    fun paymentOnHandover() = StorePaymentMethods { setOf(PaymentMethod.CASH, PaymentMethod.CARD) }

    @Bean
    @Profile("!local")
    fun noPayments() = StorePaymentMethods { emptySet() }
}
