package io.github.velosobr.menulabs.accounts

import jakarta.servlet.DispatcherType
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.HttpSecurityDsl
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.security.web.savedrequest.NullRequestCache
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher
import org.springframework.security.web.util.matcher.DispatcherTypeRequestMatcher
import org.springframework.security.web.util.matcher.OrRequestMatcher
import org.springframework.security.web.util.matcher.RequestMatcher

private fun route(method: HttpMethod, path: String): RequestMatcher = PathPatternRequestMatcher.withDefaults().matcher(method, path)

private val publicRoutes = OrRequestMatcher(
    route(HttpMethod.POST, "/auth/registrations"),
    route(HttpMethod.POST, "/auth/sessions"),
    route(HttpMethod.POST, "/auth/refresh"),
    route(HttpMethod.POST, "/auth/sign-out"),
    route(HttpMethod.POST, "/auth/password-reset-requests"),
    route(HttpMethod.POST, "/auth/password-resets"),
    // Customers buy without an account.
    route(HttpMethod.POST, "/stores/{storeId}/orders"),
    route(HttpMethod.GET, "/storefront/orders/{trackingCode}"),
    route(HttpMethod.GET, "/storefront/stores/{slug}"),
    route(HttpMethod.GET, "/storefront/stores/{storeId}/menu"),
    route(HttpMethod.GET, "/images/**"),
    route(HttpMethod.GET, "/actuator/health/**"),
    route(HttpMethod.GET, "/v3/api-docs/**"),
    route(HttpMethod.GET, "/swagger-ui.html"),
    route(HttpMethod.GET, "/swagger-ui/**"),
)

private val adminRoutes = PathPatternRequestMatcher.withDefaults().matcher("/admin/**")

@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    // These routes ignore the access token, so an expired one does not block them.
    @Bean
    @Order(1)
    fun publicRoutesFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            securityMatcher(publicRoutes)
            withoutBrowserFeatures()
            authorizeHttpRequests { authorize(anyRequest, permitAll) }
        }
        return http.build()
    }

    @Bean
    @Order(2)
    fun protectedRoutesFilterChain(
        http: HttpSecurity,
        memberStoreAccess: MemberStoreAccess,
        administrators: Administrators,
    ): SecurityFilterChain {
        val unauthorized = AuthenticationEntryPoint { _, response, _ ->
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
            response.sendError(HttpStatus.UNAUTHORIZED.value())
        }
        // The store of someone else looks like one that does not exist.
        val refused = AccessDeniedHandler { request, response, _ ->
            val status = if (adminRoutes.matches(request)) HttpStatus.FORBIDDEN else HttpStatus.NOT_FOUND
            response.sendError(status.value())
        }
        http {
            withoutBrowserFeatures()
            authorizeHttpRequests {
                authorize(DispatcherTypeRequestMatcher(DispatcherType.ERROR), permitAll)
                authorize(DispatcherTypeRequestMatcher(DispatcherType.ASYNC), permitAll)
                authorize(adminRoutes, administrators)
                authorize("/stores/{storeId}/**", memberStoreAccess)
                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer {
                authenticationEntryPoint = unauthorized
                jwt { }
            }
            exceptionHandling {
                authenticationEntryPoint = unauthorized
                accessDeniedHandler = refused
            }
        }
        return http.build()
    }

    private fun HttpSecurityDsl.withoutBrowserFeatures() {
        csrf { disable() }
        logout { disable() }
        requestCache { requestCache = NullRequestCache() }
        sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
    }
}
