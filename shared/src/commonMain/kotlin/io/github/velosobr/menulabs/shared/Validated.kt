package io.github.velosobr.menulabs.shared

public sealed interface Validated<out T> {

    public data class Valid<out T>(val value: T) : Validated<T>

    public data class Invalid(val errors: List<DomainError>) : Validated<Nothing> {
        init {
            require(errors.isNotEmpty()) { "An invalid result needs an error" }
        }
    }
}

public data class DomainError(
    val code: DomainErrorCode,
    val path: String,
    val params: Map<String, Long> = emptyMap(),
)

public enum class DomainErrorCode {
    INVALID_QUANTITY,
    PRODUCT_UNAVAILABLE,
    VARIANT_REQUIRED,
    VARIANT_UNAVAILABLE,
    OPTION_UNAVAILABLE,
    OPTION_NOT_REPEATABLE,
    GROUP_BELOW_MIN,
    GROUP_ABOVE_MAX,
}
