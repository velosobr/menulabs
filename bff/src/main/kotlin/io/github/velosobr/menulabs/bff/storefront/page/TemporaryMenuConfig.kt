package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(site-menu): replace with the menu of the contract. These products are the ones that the backend sells locally.
@Configuration(proxyBeanMethods = false)
class TemporaryMenuConfig {

    @Bean
    @Profile("local")
    fun sampleMenus() = StoreMenus {
        listOf(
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
    fun emptyMenus() = StoreMenus { emptyList() }

    // TODO(site-assembly): replace with the products of the menu. No link leads to this one, and the backend does not sell it.
    @Bean
    @Profile("local")
    fun sampleProducts() = StoreProducts { _, productId -> sampleProduct.takeIf { it.product.id == productId } }

    @Bean
    @Profile("!local")
    fun noProducts() = StoreProducts { _, _ -> null }
}

internal val sampleProduct = ProductDetails(
    Product(
        id = "acai-no-copo",
        name = "Açaí no copo",
        available = true,
        variants = listOf(
            ProductVariant("small", "300 ml", Money(1600), available = true),
            ProductVariant("medium", "500 ml", Money(2000), available = true),
            ProductVariant("large", "700 ml", Money(2600), available = true),
        ),
        groups = listOf(
            OptionGroup(
                id = "toppings",
                name = "Acompanhamentos",
                min = 0,
                max = 6,
                includedQuantity = 3,
                allowRepeat = false,
                options = listOf(
                    Option("granola", "Granola", Money(200), available = true),
                    Option("banana", "Banana", Money(200), available = true),
                    Option("strawberry", "Morango", Money(300), available = true),
                    Option("hazelnut-cream", "Creme de avelã", Money(500), available = true),
                    Option("powdered-milk", "Leite em pó", Money(200), available = true),
                ),
            ),
        ),
    ),
    description = "Açaí batido na hora. Monte do seu jeito.",
    drawing = CupDrawing(
        baseColor = "#4b1a5e",
        toppings = mapOf(
            "granola" to ToppingDrawing(ToppingShape.GRAIN, "#b87a35"),
            "banana" to ToppingDrawing(ToppingShape.SLICE, "#f6dc8c"),
            "strawberry" to ToppingDrawing(ToppingShape.BERRY, "#d93a4a"),
            "hazelnut-cream" to ToppingDrawing(ToppingShape.SAUCE, "#5b3420"),
            "powdered-milk" to ToppingDrawing(ToppingShape.POWDER, "#fbf6e9"),
        ),
    ),
)
