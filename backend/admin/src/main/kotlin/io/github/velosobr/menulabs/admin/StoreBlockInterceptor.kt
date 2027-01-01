package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreBlocks
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import jakarta.servlet.DispatcherType
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.util.UUID

@Component
class RecordedStoreBlocks(
    private val storeTransactions: StoreTransactions,
    private val storeBlockRepository: StoreBlockRepository,
) : StoreBlocks {

    override fun isBlocked(storeId: StoreId): Boolean = storeTransactions.inStore(storeId) { storeBlockRepository.existsBlock(storeId) }
}

@Configuration(proxyBeanMethods = false)
class StoreBlockConfig(private val storeBlocks: StoreBlocks) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(StoreBlockInterceptor(storeBlocks))
    }
}

private class StoreBlockInterceptor(private val storeBlocks: StoreBlocks) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        // The end of a live channel comes here again, when the answer was already sent.
        if (request.dispatcherType == DispatcherType.REQUEST) requestedStore(request)?.let { requireUnblocked(it, request) }
        return true
    }

    private fun requireUnblocked(storeId: StoreId, request: HttpServletRequest) {
        if (!storeBlocks.isBlocked(storeId)) return
        // Only a member of the store reaches this point with a session.
        throw if (request.userPrincipal == null) notFound() else ProblemException(HttpStatus.FORBIDDEN, "STORE_BLOCKED")
    }

    private fun requestedStore(request: HttpServletRequest): StoreId? {
        val variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) as? Map<*, *>
        return try {
            (variables?.get("storeId") as? String)?.let { StoreId(UUID.fromString(it)) }
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
