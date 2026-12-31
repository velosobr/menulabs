package io.github.velosobr.menulabs.bff.backend

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer
import org.springframework.web.service.registry.ImportHttpServices

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "backend", types = [BackendAccountApi::class, BackendAuthApi::class, BackendHealthApi::class, BackendImageApi::class, BackendOrderApi::class])
class BackendClientConfig {

    @Bean
    fun backendAddress(@Value("\${menulabs.backend.url}") url: String) = RestClientHttpServiceGroupConfigurer { groups ->
        groups.filterByName("backend").forEachClient { _, client -> client.baseUrl(url) }
    }
}
