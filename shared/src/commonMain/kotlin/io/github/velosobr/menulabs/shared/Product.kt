package io.github.velosobr.menulabs.shared

public data class Product(
    val id: String,
    val name: String,
    val available: Boolean,
    val price: Money? = null,
    val variants: List<ProductVariant> = emptyList(),
    val groups: List<OptionGroup>,
) {
    init {
        require((price == null) == variants.isNotEmpty()) { "A product has either a price or variants" }
        require(groups.size <= MAX_GROUPS) { "Too many groups: ${groups.size}" }
        price?.let(::requirePrice)
    }

    public companion object {
        public const val MAX_GROUPS: Int = 20
    }
}

public data class ProductVariant(
    val id: String,
    val name: String,
    val price: Money,
    val available: Boolean,
    val groupOverrides: Map<String, GroupOverride> = emptyMap(),
) {
    init {
        requirePrice(price)
    }
}

public data class GroupOverride(
    val min: Int? = null,
    val max: Int? = null,
    val includedQuantity: Int? = null,
)

public data class OptionGroup(
    val id: String,
    val name: String,
    val min: Int,
    val max: Int,
    val includedQuantity: Int,
    val allowRepeat: Boolean,
    val options: List<Option>,
) {
    init {
        require(max in 1..MAX_UNITS) { "Group maximum out of range: $max" }
        require(min in 0..max) { "Group minimum out of range: $min" }
        require(includedQuantity in 0..max) { "Included quantity out of range: $includedQuantity" }
    }

    internal fun with(override: GroupOverride?): OptionGroup =
        if (override == null) {
            this
        } else {
            copy(
                min = override.min ?: min,
                max = override.max ?: max,
                includedQuantity = override.includedQuantity ?: includedQuantity,
            )
        }

    public companion object {
        public const val MAX_UNITS: Int = 30
    }
}

public data class Option(
    val id: String,
    val name: String,
    val price: Money,
    val available: Boolean,
) {
    init {
        requirePrice(price)
    }
}
