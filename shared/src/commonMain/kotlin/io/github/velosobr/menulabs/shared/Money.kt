package io.github.velosobr.menulabs.shared

import kotlin.jvm.JvmInline

@JvmInline
public value class Money(public val minorUnits: Long) : Comparable<Money> {

    public operator fun plus(other: Money): Money = Money(minorUnits + other.minorUnits)

    public operator fun minus(other: Money): Money = Money(minorUnits - other.minorUnits)

    public operator fun times(quantity: Int): Money = Money(minorUnits * quantity)

    override fun compareTo(other: Money): Int = minorUnits.compareTo(other.minorUnits)

    public companion object {
        public val ZERO: Money = Money(0)
        public val MAX_PRICE: Money = Money(9_999_999)
    }
}

internal fun requirePrice(price: Money) {
    require(price in Money.ZERO..Money.MAX_PRICE) { "Price out of range: ${price.minorUnits}" }
}

internal fun Iterable<Money>.sum(): Money = fold(Money.ZERO, Money::plus)
