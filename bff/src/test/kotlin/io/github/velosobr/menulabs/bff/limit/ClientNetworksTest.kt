package io.github.velosobr.menulabs.bff.limit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.mock.web.MockHttpServletRequest

private const val CLIENT = "203.0.113.7"
private const val PROXY = "10.0.0.5"

class ClientNetworksTest {

    private val behindProxies = ClientNetworks(listOf("10.0.0.0/8", " 2001:db8:ffff::/48"))
    private val direct = ClientNetworks(listOf(""))

    @Test
    fun `without a proxy no header changes the network`() {
        val networks = listOf("X-Forwarded-For", "Forwarded", "X-Real-IP", "X-Client-IP", "CF-Connecting-IP")
            .map { header -> direct.networkOf(request(CLIENT, header to "198.51.100.1")) }

        assertEquals(setOf(direct.networkOf(request(CLIENT))), networks.toSet())
    }

    @Test
    fun `only the address that the proxy added counts`() {
        val expected = behindProxies.networkOf(request(CLIENT))

        listOf(
            CLIENT,
            "198.51.100.1, $CLIENT",
            "198.51.100.1, 10.9.9.9, $CLIENT",
            "not-an-address, $CLIENT",
            "$CLIENT, 10.0.0.6",
            "198.51.100.1,$CLIENT,2001:db8:ffff::9",
        ).forEach { assertEquals(expected, behindProxies.networkOf(request(PROXY, "X-Forwarded-For" to it))) { it } }

        val twoHeaders = request(PROXY, "X-Forwarded-For" to "198.51.100.1", "X-Forwarded-For" to CLIENT)
        assertEquals(expected, behindProxies.networkOf(twoHeaders))
    }

    @Test
    fun `a client that is not a proxy cannot pretend to be behind one`() {
        assertEquals(
            behindProxies.networkOf(request(CLIENT)),
            behindProxies.networkOf(request(CLIENT, "X-Forwarded-For" to "198.51.100.1, 10.0.0.1")),
        )
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "unknown", "evil.example", "$CLIENT:1234", "10.0.0.999"])
    fun `an address that cannot be read counts as the proxy, without asking a name server`(text: String) {
        assertEquals(behindProxies.networkOf(request(PROXY)), behindProxies.networkOf(request(PROXY, "X-Forwarded-For" to text)))
    }

    @Test
    fun `the first 64 bits of IPv6 are one network`() {
        val network = direct.networkOf(request("2001:db8:1:2::1"))

        assertEquals(network, direct.networkOf(request("2001:db8:1:2:ffff:ffff:ffff:ffff")))
        assertNotEquals(network, direct.networkOf(request("2001:db8:1:3::1")))
        assertEquals(direct.networkOf(request(CLIENT)), direct.networkOf(request("::ffff:$CLIENT")))
    }

    @ParameterizedTest
    @ValueSource(strings = ["proxy.example", "10.0.0.0/33", "0.0.0.0/0", "10.0.0.0/x"])
    fun `an invalid proxy is refused at the start`(proxy: String) {
        assertThrows(IllegalArgumentException::class.java) { ClientNetworks(listOf(proxy)) }
    }

    private fun request(address: String, vararg headers: Pair<String, String>) = MockHttpServletRequest().apply {
        remoteAddr = address
        headers.forEach { (name, value) -> addHeader(name, value) }
    }
}
