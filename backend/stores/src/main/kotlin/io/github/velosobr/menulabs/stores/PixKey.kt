package io.github.velosobr.menulabs.stores

private const val MAX_EMAIL_LENGTH = 77

private val cpfPattern = Regex("""\d{3}\.?\d{3}\.?\d{3}-?\d{2}""")
private val cnpjPattern = Regex("""[0-9A-Z]{2}\.?[0-9A-Z]{3}\.?[0-9A-Z]{3}/?[0-9A-Z]{4}-?\d{2}""")
private val brazilianPhonePattern = Regex("""\+55[1-9]{2}(9\d{8}|[2-8]\d{7})""")
private val foreignPhonePattern = Regex("""\+(?!55)[1-9]\d{7,14}""")
private val randomPattern = Regex("""[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}""")
private val emailPattern = Regex("""[a-z0-9.!#$&'*+/=?^_`{|}~-]+@[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)+""")

private val documentPunctuation = Regex("[./-]")
private val phonePunctuation = Regex("[ ()-]")

enum class PixKeyType { CPF, CNPJ, PHONE, EMAIL, RANDOM }

/** In the format of the DICT, the directory of keys of the Central Bank. */
data class PixKey(val type: PixKeyType, val value: String) {

    /** Enough for the store to recognize the key, and not enough to use it. */
    val hint: String
        get() = when (type) {
            PixKeyType.CPF -> "***.${value.substring(3, 6)}.${value.substring(6, 9)}-**"
            PixKeyType.CNPJ -> "**.${value.substring(2, 5)}.${value.substring(5, 8)}/${value.substring(8, 12)}-**"
            PixKeyType.PHONE, PixKeyType.RANDOM -> "${value.first().takeIf { it == '+' } ?: ""}********${value.takeLast(4)}"
            PixKeyType.EMAIL -> "${value.first()}***${value.substring(value.indexOf('@'))}"
        }

    override fun toString(): String = type.name
}

/** Null when the text is not a key. A doubtful one is never completed, because it could belong to someone else. */
internal fun parsePixKey(text: String): PixKey? {
    val typed = text.trim()
    return when {
        typed.length > MAX_EMAIL_LENGTH -> null
        '@' in typed -> keyOf(PixKeyType.EMAIL, typed.lowercase(), emailPattern::matches)
        typed.startsWith('+') -> keyOf(PixKeyType.PHONE, typed.replace(phonePunctuation, "")) {
            brazilianPhonePattern.matches(it) || foreignPhonePattern.matches(it)
        }
        cpfPattern.matches(typed) -> keyOf(PixKeyType.CPF, typed.replace(documentPunctuation, "")) { hasCheckDigits(it, maxWeight = 11) }
        cnpjPattern.matches(typed.uppercase()) ->
            keyOf(PixKeyType.CNPJ, typed.uppercase().replace(documentPunctuation, "")) { hasCheckDigits(it, maxWeight = 9) }
        else -> keyOf(PixKeyType.RANDOM, typed.lowercase(), randomPattern::matches)
    }
}

private fun keyOf(type: PixKeyType, value: String, isValid: (String) -> Boolean): PixKey? = if (isValid(value)) PixKey(type, value) else null

/** The weights grow from the right, from 2 to [maxWeight], and start again. */
private fun hasCheckDigits(document: String, maxWeight: Int): Boolean {
    val base = document.dropLast(2)
    val first = checkDigitOf(base, maxWeight)
    return document.toSet().size > 1 && document == "$base$first${checkDigitOf("$base$first", maxWeight)}"
}

private fun checkDigitOf(text: String, maxWeight: Int): Int {
    val sum = text.reversed().mapIndexed { index, character -> (character - '0') * (2 + index % (maxWeight - 1)) }.sum()
    val remainder = sum % 11
    return if (remainder < 2) 0 else 11 - remainder
}
