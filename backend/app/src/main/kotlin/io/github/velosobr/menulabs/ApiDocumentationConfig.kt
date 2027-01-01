package io.github.velosobr.menulabs

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

private const val ACCESS_TOKEN = "accessToken"

@Configuration(proxyBeanMethods = false)
@Profile("local")
class ApiDocumentationConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("MenuLabs backend")
                .version("0")
                .description("Internal API, called only by the BFF. Until the settings of the stores exist, every order is for pickup."),
        )
        .components(Components().addSecuritySchemes(ACCESS_TOKEN, SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer")))
        .addSecurityItem(SecurityRequirement().addList(ACCESS_TOKEN))
}
