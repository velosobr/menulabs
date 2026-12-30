package io.github.velosobr.menulabs.menu

import io.github.velosobr.menulabs.common.menu.StoreMenu
import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.Product
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(be-catalog): replace with the menu of each store.
@Configuration(proxyBeanMethods = false)
class TemporaryMenuConfig {

    @Bean
    @Profile("local")
    fun sampleMenus() = StoreMenus {
        menuOf(
            Product("x-salada", "X-salada", available = true, price = Money(2200), groups = emptyList()),
            Product("batata-frita", "Batata frita", available = true, price = Money(1200), groups = emptyList()),
            Product("suco-de-laranja", "Suco de laranja", available = true, price = Money(800), groups = emptyList()),
            Product("brownie", "Brownie", available = false, price = Money(1000), groups = emptyList()),
        )
    }

    @Bean
    @Profile("!local")
    fun emptyMenus() = StoreMenus { menuOf() }

    private fun menuOf(vararg products: Product) = StoreMenu(
        currency = "BRL",
        settings = OrderSettings(
            delivery = null,
            pickupEnabled = true,
            minimumOrder = Money.ZERO,
            paymentMethods = setOf(PaymentMethod.CASH, PaymentMethod.CARD),
        ),
        products = products.toList(),
    )
}
