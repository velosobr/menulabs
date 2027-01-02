package io.github.velosobr.menulabs.app.core.presentation

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.error_app_update_required
import io.github.velosobr.menulabs.app.resources.error_forbidden
import io.github.velosobr.menulabs.app.resources.error_network
import io.github.velosobr.menulabs.app.resources.error_not_found
import io.github.velosobr.menulabs.app.resources.error_service_unavailable
import io.github.velosobr.menulabs.app.resources.error_store_blocked
import io.github.velosobr.menulabs.app.resources.error_too_many_requests
import io.github.velosobr.menulabs.app.resources.error_unauthorized
import io.github.velosobr.menulabs.app.resources.error_unknown
import org.jetbrains.compose.resources.StringResource

val ApiError.message: StringResource
    get() = when (this) {
        ApiError.NETWORK -> Res.string.error_network
        ApiError.SERVICE_UNAVAILABLE -> Res.string.error_service_unavailable
        ApiError.TOO_MANY_REQUESTS -> Res.string.error_too_many_requests
        ApiError.UNAUTHORIZED -> Res.string.error_unauthorized
        ApiError.FORBIDDEN -> Res.string.error_forbidden
        ApiError.STORE_BLOCKED -> Res.string.error_store_blocked
        ApiError.NOT_FOUND -> Res.string.error_not_found
        ApiError.APP_UPDATE_REQUIRED -> Res.string.error_app_update_required
        ApiError.INVALID_CREDENTIALS, ApiError.CURSOR_EXPIRED, ApiError.ORDER_CONFLICT, ApiError.INVALID_RESPONSE, ApiError.UNKNOWN -> Res.string.error_unknown
    }
