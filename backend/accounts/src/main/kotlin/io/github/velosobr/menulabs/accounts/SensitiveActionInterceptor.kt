package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.RecentPassword
import io.github.velosobr.menulabs.common.access.SensitiveAction
import io.github.velosobr.menulabs.common.api.ProblemException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.time.Duration
import java.time.Instant

private val RECENT_PASSWORD: Duration = Duration.ofMinutes(5)

@Configuration(proxyBeanMethods = false)
class SensitiveActionConfig(private val recentPassword: RecentPassword) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(SensitiveActionInterceptor(recentPassword))
    }
}

@Component
class CallerRecentPassword : RecentPassword {

    override fun requireRecentPassword() {
        val token = SecurityContextHolder.getContext().authentication?.principal as? Jwt
            ?: throw ProblemException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED")
        if (token.authenticatedAt < Instant.now() - RECENT_PASSWORD) {
            throw ProblemException(HttpStatus.FORBIDDEN, "REAUTHENTICATION_REQUIRED")
        }
    }
}

private class SensitiveActionInterceptor(private val recentPassword: RecentPassword) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (handler is HandlerMethod && handler.hasMethodAnnotation(SensitiveAction::class.java)) recentPassword.requireRecentPassword()
        return true
    }
}
