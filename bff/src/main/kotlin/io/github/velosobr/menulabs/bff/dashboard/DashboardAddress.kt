package io.github.velosobr.menulabs.bff.dashboard

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.net.URI

private val defaultPorts = mapOf("http" to 80, "https" to 443)

@Component
class DashboardAddress(@Value("\${menulabs.dashboard.url}") url: String) {

    private val address = parseOrigin(url)
    private val host = listOfNotNull(
        address.host.lowercase(),
        address.port.takeUnless { it == -1 || it == defaultPorts[address.scheme] },
    ).joinToString(":")
    val origin = "${address.scheme}://$host"

    fun isHost(hostHeader: String?): Boolean = hostHeader.equals(host, ignoreCase = true)
}

private fun parseOrigin(url: String): URI {
    val address = URI(url.removeSuffix("/"))
    require(address.scheme in defaultPorts && address.host != null && "$address" == "${address.scheme}://${address.host}${portOf(address)}") {
        "menulabs.dashboard.url must be a complete address without a path, such as https://painel.example.com"
    }
    return address
}

private fun portOf(address: URI) = if (address.port == -1) "" else ":${address.port}"
