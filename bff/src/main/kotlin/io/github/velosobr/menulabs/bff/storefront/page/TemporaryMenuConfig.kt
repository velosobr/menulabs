package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Money
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(bff-storefront): replace with the menu of the backend. These products are the ones that the backend sells locally.
@Configuration(proxyBeanMethods = false)
class TemporaryMenuConfig {

    @Bean
    @Profile("local")
    fun sampleMenus() = StoreMenus {
        openStoreWith(
            MenuSection(
                "lanches",
                "Lanches",
                listOf(MenuProduct("x-salada", "X-salada", "Carne, queijo, alface, tomate e molho da casa", Money(2200))),
            ),
            MenuSection(
                "acompanhamentos",
                "Acompanhamentos",
                listOf(MenuProduct("batata-frita", "Batata frita", "Porção individual, com sal e alecrim", Money(1200))),
            ),
            MenuSection(
                "bebidas",
                "Bebidas",
                listOf(MenuProduct("suco-de-laranja", "Suco de laranja", "Copo de 300 ml", Money(800))),
            ),
        )
    }

    @Bean
    @Profile("!local")
    fun emptyMenus() = StoreMenus {
        StoreMenu(StoreAvailability.Closed(nextOpening = null), emptyList(), Fulfillment(delivery = null, Money.ZERO), emptyList())
    }

    private fun openStoreWith(vararg sections: MenuSection) =
        StoreMenu(StoreAvailability.Open, emptyList(), Fulfillment(delivery = null, Money.ZERO), sections.toList(), listOf(PaymentMethod.CASH, PaymentMethod.CARD))
}
