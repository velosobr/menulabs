package io.github.velosobr.menulabs.bff.limit

import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.net.Inet6Address
import java.net.InetAddress
import java.util.HexFormat

private const val FORWARDED_FOR = "X-Forwarded-For"
private const val IPV6_NETWORK_BYTES = 8

@Component
class ClientNetworks(@Value("\${menulabs.trusted-proxies}") trustedProxies: List<String>) {

    private val trustedRanges = trustedProxies.filter { it.isNotBlank() }.map { AddressRange.parse(it.trim()) }

    /** Everyone behind the same address, or the same /64 of IPv6. */
    fun networkOf(request: HttpServletRequest): String {
        val address = clientAddressOf(request)
        val bytes = if (address is Inet6Address) address.address.copyOf(IPV6_NETWORK_BYTES) else address.address
        return HexFormat.of().formatHex(bytes)
    }

    private fun clientAddressOf(request: HttpServletRequest): InetAddress {
        var address = InetAddress.ofLiteral(request.remoteAddr)
        val forwarded = request.getHeaders(FORWARDED_FOR).toList().flatMap { it.split(',') }.map { it.trim() }
        for (previous in forwarded.asReversed()) {
            if (trustedRanges.none { address in it }) return address
            address = parseAddress(previous) ?: return address
        }
        return address
    }

    private fun parseAddress(text: String): InetAddress? =
        try {
            InetAddress.ofLiteral(text)
        } catch (_: IllegalArgumentException) {
            null
        }
}

private class AddressRange(private val first: ByteArray, private val prefixBits: Int) {

    operator fun contains(address: InetAddress): Boolean {
        val bytes = address.address
        return bytes.size == first.size && (0 until prefixBits).all { bitOf(bytes, it) == bitOf(first, it) }
    }

    private fun bitOf(bytes: ByteArray, index: Int): Int = bytes[index / Byte.SIZE_BITS].toInt() shr (Byte.SIZE_BITS - 1 - index % Byte.SIZE_BITS) and 1

    companion object {

        fun parse(text: String): AddressRange {
            val bytes = InetAddress.ofLiteral(text.substringBefore('/')).address
            val maxBits = bytes.size * Byte.SIZE_BITS
            val prefixBits = if ('/' in text) text.substringAfter('/').toInt() else maxBits
            require(prefixBits in 1..maxBits) { "menulabs.trusted-proxies has an invalid range: $text" }
            return AddressRange(bytes, prefixBits)
        }
    }
}
