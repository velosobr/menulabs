package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.shared.PaymentMethod
import java.text.Normalizer

private val accents = Regex("""\p{Mn}+""")
private val typographicApostrophes = Regex("[‘’]")

data class PaymentSettings(val methods: Set<PaymentMethod> = emptySet(), val pix: PixAccount? = null)

/** The receiver and the city are kept as the store typed them. */
data class PixAccount(val key: PixKey, val receiverName: String, val receiverCity: String) {
    override fun toString(): String = "PixAccount(key=$key)"
}

/** Writes the text as it goes in the Pix code. Null when it is blank or has a character without an equivalent. */
internal fun pixTextOf(text: String): String? =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        .replace(accents, "")
        .replace(typographicApostrophes, "'")
        .takeIf { it.isNotBlank() && it.all { character -> character in ' '..'~' } }
