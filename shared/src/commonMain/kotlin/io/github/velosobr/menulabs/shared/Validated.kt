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
    FULFILLMENT_NOT_AVAILABLE,
    NEIGHBORHOOD_NOT_SERVED,
    BELOW_MINIMUM_ORDER,
    EMPTY_ORDER,
    TOO_MANY_ITEMS,
    INVALID_QUANTITY,
    INVALID_SUBTOTAL,
    PRODUCT_UNAVAILABLE,
    VARIANT_REQUIRED,
    VARIANT_UNAVAILABLE,
    OPTION_UNAVAILABLE,
    OPTION_NOT_REPEATABLE,
    GROUP_BELOW_MIN,
    GROUP_ABOVE_MAX,
    TOTAL_CHANGED,
    PAYMENT_METHOD_NOT_AVAILABLE,
    CHANGE_BELOW_TOTAL,
    CHANGE_NOT_APPLICABLE,
    BRAND_COLOR_INVALID,
    INVALID_ORDER_TRANSITION,
    PAYMENT_NOT_CONFIRMED,
    REASON_REQUIRED,
}
