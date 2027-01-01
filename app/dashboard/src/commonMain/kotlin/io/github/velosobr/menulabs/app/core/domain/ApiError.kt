package io.github.velosobr.menulabs.app.core.domain

enum class ApiError {
    NETWORK,
    INVALID_RESPONSE,
    UNKNOWN,
    INVALID_CREDENTIALS,
    UNAUTHORIZED,
    FORBIDDEN,
    STORE_BLOCKED,
    NOT_FOUND,
    APP_UPDATE_REQUIRED,
    CURSOR_EXPIRED,
    TOO_MANY_REQUESTS,
    SERVICE_UNAVAILABLE,
}
