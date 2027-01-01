package io.github.velosobr.menulabs.accounts

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.authorization.AuthorizationManager
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.web.access.intercept.RequestAuthorizationContext
import java.util.UUID
import java.util.function.Supplier

@ConfigurationProperties("menulabs.admin")
class AdministratorProperties(val accountIds: Set<UUID> = emptySet())

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AdministratorProperties::class)
class AdministratorConfig {

    @Bean
    fun administrators(properties: AdministratorProperties) = Administrators(properties.accountIds)
}

class Administrators(private val accountIds: Set<UUID>) : AuthorizationManager<RequestAuthorizationContext> {

    override fun authorize(caller: Supplier<out Authentication?>, context: RequestAuthorizationContext): AuthorizationDecision {
        val token = caller.get()?.principal as? Jwt
        return AuthorizationDecision(token != null && token.userId.value in accountIds)
    }
}
