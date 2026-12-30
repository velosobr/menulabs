package io.github.velosobr.menulabs.bff.store

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

// TODO(be-store-profile): replace with the stores of the backend.
@Configuration(proxyBeanMethods = false)
class TemporaryStoresConfig {

    @Bean
    @Profile("local")
    fun sampleStores() = Stores(
        listOf(
            sampleStore("b0a5a270-0000-4000-8000-000000000027", "Brasa 27", "brasa-27"),
            sampleStore("b0a5a270-0000-4000-8000-000000000028", "Massa da Praça", "massa-da-praca"),
        ),
    )

    @Bean
    @Profile("!local")
    fun noStores() = Stores(emptyList())

    private fun sampleStore(id: String, name: String, slug: String) = Store(
        id = id,
        profile = PublicStore(name, slug, "http://localhost:8081/$slug", currency = "BRL", timeZone = "America/Sao_Paulo"),
        address = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP"),
    )
}
