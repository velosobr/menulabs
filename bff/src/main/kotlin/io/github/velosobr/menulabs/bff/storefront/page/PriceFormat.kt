package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Money
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

internal fun Money.format(currencyCode: String, locale: Locale): String {
    val storeCurrency = Currency.getInstance(currencyCode)
    val digits = storeCurrency.defaultFractionDigits
    val format = NumberFormat.getCurrencyInstance(locale).apply {
        currency = storeCurrency
        minimumFractionDigits = digits
        maximumFractionDigits = digits
    }
    return format.format(BigDecimal.valueOf(minorUnits, digits))
}
