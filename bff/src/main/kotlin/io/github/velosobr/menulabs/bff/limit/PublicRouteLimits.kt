package io.github.velosobr.menulabs.bff.limit

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.time.Duration

@Configuration(proxyBeanMethods = false)
class PublicRouteLimits(private val clientNetworks: ClientNetworks) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        val orders = RequestLimit(atOnce = 30, oneEvery = Duration.ofSeconds(15))
        val orderStatus = RequestLimit(atOnce = 600, oneEvery = Duration.ofMillis(100))

        registry.addInterceptor(
            limitWith { request ->
                if (request.method == HttpMethod.POST.name()) orders.spendOrRefuse(clientNetworks.networkOf(request), slugOf(request))
            },
        ).addPathPatterns("/api/storefront/stores/{slug}/orders")

        registry.addInterceptor(limitWith { orderStatus.spendOrRefuse(clientNetworks.networkOf(it)) })
            .addPathPatterns("/api/storefront/orders/{trackingCode}")
    }

    private fun slugOf(request: HttpServletRequest): String =
        (request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) as? Map<*, *>)?.get("slug").toString()

    private fun limitWith(spend: (HttpServletRequest) -> Unit) = object : HandlerInterceptor {
        override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
            spend(request)
            return true
        }
    }
}
