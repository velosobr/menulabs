package io.github.velosobr.menulabs.bff.logging

private const val NOT_INSIDE_A_WORD = """(?<![\w-])"""
private const val NOT_BEFORE_A_WORD = """(?![\w-])"""

private val masks = listOf(
    // Access tokens are JWTs, refresh tokens start with mlr_ and password reset tokens with mlp_.
    Regex("""eyJ[\w-]+\.[\w-]+\.[\w-]*|ml[rp]_[\w-]+""") to "[token]",
    Regex("""[\w.%+-]+@[\w-]+(?:\.[\w-]+)+""") to "[email]",
    Regex("""$NOT_INSIDE_A_WORD\d{3}\.\d{3}\.\d{3}-\d{2}$NOT_BEFORE_A_WORD""") to "[cpf]",
    Regex("""\+\d{8,15}$NOT_BEFORE_A_WORD""") to "[phone]",
    Regex("""(?:\+55 ?)?(?:\(\d{2}\) ?|$NOT_INSIDE_A_WORD\d{2} )9?\d{4}[- ]?\d{4}$NOT_BEFORE_A_WORD""") to "[phone]",
    // CPF, phone with area code, and phone with the Brazilian country code have 10 to 13 digits.
    Regex("""$NOT_INSIDE_A_WORD(?:55)?\d{10,11}$NOT_BEFORE_A_WORD""") to "[number]",
)

internal fun maskPersonalData(text: String): String =
    masks.fold(text) { masked, (pattern, replacement) -> pattern.replace(masked, replacement) }
