package io.github.velosobr.menulabs.bff.session

import io.github.velosobr.menulabs.bff.dashboard.DashboardAddress
import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.problemOf
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration(proxyBeanMethods = false)
class SessionOriginConfig(private val dashboardAddress: DashboardAddress) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(OnlyTheDashboard(dashboardAddress.origin)).addPathPatterns("/api/auth/**")
    }
}

private class OnlyTheDashboard(private val dashboardOrigin: String) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val origins = request.getHeaders(HttpHeaders.ORIGIN).toList()
        if (origins.any { it != dashboardOrigin }) throw ProblemException(problemOf(HttpStatus.FORBIDDEN))
        return true
    }
}
