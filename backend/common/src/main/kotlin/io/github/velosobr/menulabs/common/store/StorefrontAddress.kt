package io.github.velosobr.menulabs.common.store

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

class StorefrontAddress(publicUrl: String) {

    private val baseUrl = publicUrl.removeSuffix("/")

    fun urlOf(path: String): String = "$baseUrl/$path"
}

@ConfigurationProperties("menulabs.storefront")
class StorefrontProperties(val publicUrl: String = "")

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(StorefrontProperties::class)
class StorefrontConfig {

    @Bean
    fun storefrontAddress(properties: StorefrontProperties): StorefrontAddress {
        check(properties.publicUrl.isNotBlank()) {
            "The links and the images need the public address of the storefront. Set MENULABS_STOREFRONT_URL, such as https://menulabs.example."
        }
        return StorefrontAddress(properties.publicUrl)
    }
}
