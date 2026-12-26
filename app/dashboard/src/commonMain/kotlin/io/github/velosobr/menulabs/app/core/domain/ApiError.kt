package io.github.velosobr.menulabs.app.core.domain

enum class ApiError {
    NETWORK,
    INVALID_RESPONSE,
    UNKNOWN,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    APP_UPDATE_REQUIRED,
    TOO_MANY_REQUESTS,
    SERVICE_UNAVAILABLE,
}
