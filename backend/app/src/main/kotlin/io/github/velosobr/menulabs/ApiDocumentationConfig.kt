package io.github.velosobr.menulabs

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration(proxyBeanMethods = false)
@Profile("local")
class ApiDocumentationConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("MenuLabs backend")
            .version("0")
            .description("Internal API, called only by the BFF. It has no business endpoints yet, only the health check."),
    )
}
