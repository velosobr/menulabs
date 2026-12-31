package io.github.velosobr.menulabs.common.store

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StorefrontAddressTest {

    @Test
    fun `the backend does not start without a public address`() {
        val failure = assertThrows(IllegalStateException::class.java) { StorefrontConfig().storefrontAddress(StorefrontProperties()) }

        assertTrue("MENULABS_STOREFRONT_URL" in failure.message.orEmpty())
    }

    @Test
    fun `an address starts with the public one`() {
        listOf("https://menulabs.example", "https://menulabs.example/").forEach { publicUrl ->
            val address = StorefrontConfig().storefrontAddress(StorefrontProperties(publicUrl))

            assertEquals("https://menulabs.example/images/1/320.webp", address.urlOf("images/1/320.webp"))
        }
    }
}
