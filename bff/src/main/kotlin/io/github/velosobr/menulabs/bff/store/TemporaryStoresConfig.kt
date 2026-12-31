package io.github.velosobr.menulabs.bff.store

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(bff-storefront): replace with the stores of the backend, at /storefront/stores/{slug}.
@Configuration(proxyBeanMethods = false)
class TemporaryStoresConfig {

    @Bean
    @Profile("local")
    fun sampleStores() = Stores(
        listOf(
            sampleStore("b0a5a270-0000-4000-8000-000000000027", "Brasa 27", "brasa-27", "#C62E1F"),
            sampleStore("b0a5a270-0000-4000-8000-000000000028", "Massa da Praça", "massa-da-praca", brandColor = null),
        ),
    )

    @Bean
    @Profile("!local")
    fun noStores() = Stores(emptyList())

    private fun sampleStore(id: String, name: String, slug: String, brandColor: String?) = Store(
        id = id,
        profile = PublicStore(name, slug, "http://localhost:8081/$slug", "BRL", "America/Sao_Paulo", brandColor),
        address = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP"),
    )
}
