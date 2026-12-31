package io.github.velosobr.menulabs.app.core.data.secret

import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class DesktopSecretStoreTest {

    @Test
    fun `each system uses its own protected storage`() {
        val folder = Path.of("unused")

        assertInstanceOf(KeychainSecretStore::class.java, createSecretStore("a", folder, DesktopSystem.current("Mac OS X")))
        assertInstanceOf(DpapiSecretStore::class.java, createSecretStore("a", folder, DesktopSystem.current("Windows 11")))
        assertInstanceOf(SecretServiceStore::class.java, createSecretStore("a", folder, DesktopSystem.current("Linux")))
    }

    @Test
    fun `a Linux without the Secret Service refuses, instead of storing without protection`() {
        val store = SecretServiceStore("a", library = "missing-library")

        assertThrows<SecretStoreException> { store.write("mlr_example") }
        assertThrows<SecretStoreException> { store.read() }
        assertThrows<SecretStoreException> { store.delete() }
    }

    @Test
    fun `the name of a file hides the address and is different for each one`() {
        assertEquals(16, fileNameOf("https://a.example.com/api").length)
        assertNotEquals(fileNameOf("https://a.example.com/api"), fileNameOf("https://b.example.com/api"))
    }
}
