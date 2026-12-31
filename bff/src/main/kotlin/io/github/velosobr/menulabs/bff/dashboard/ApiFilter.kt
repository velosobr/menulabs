package io.github.velosobr.menulabs.bff.dashboard

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class ApiFilter(private val dashboardAddress: DashboardAddress) : OncePerRequestFilter() {

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val isApi = request.servletPath.startsWith("/api/")
        if (isApi) response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store")
        if (!isApi && dashboardAddress.isHost(request.getHeader(HttpHeaders.HOST))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND)
        } else {
            chain.doFilter(request, response)
        }
    }
}
