package io.github.velosobr.menulabs.app.orders.domain

private const val UNRESERVED = "-._~"

/** Opens the application, or a page in the browser when it is not installed. */
internal fun chatLink(phone: String, message: String): String = "https://wa.me/${phone.filter(Char::isDigit)}?text=${message.percentEncoded()}"

/**
 * From the best to the last resort.
 *
 * @param hasMapApps The system opens `geo:` in the map application that the person chose.
 */
internal fun mapLinks(address: Address, hasMapApps: Boolean): List<String> {
    // TODO(app-availability): add the city of the store.
    val place = listOfNotNull(address.street, address.number, address.neighborhood).joinToString(", ").percentEncoded()
    val page = "https://www.google.com/maps/search/?api=1&query=$place"
    return if (hasMapApps) listOf("geo:0,0?q=$place", page) else listOf(page)
}

private fun String.percentEncoded(): String = encodeToByteArray().joinToString("") { byte ->
    val code = byte.toInt() and 0xFF
    val char = code.toChar()
    if (char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char in UNRESERVED) {
        char.toString()
    } else {
        "%" + code.toString(radix = 16).uppercase().padStart(2, '0')
    }
}
