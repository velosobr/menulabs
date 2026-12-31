package io.github.velosobr.menulabs.app.core.data.secret

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.security.KeyStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SECRET = """{"refreshToken":"mlr_example","storeId":"açaí"}"""

class KeystoreSecretStoreTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun tearDown() = listOf("test", "other").forEach { open(it).delete() }

    @Test
    fun keepsTheSecretForTheNextTimeTheAppOpens() {
        assertNull(open().read())

        open().write(SECRET)
        assertEquals(SECRET, open().read())

        open().write("short")
        assertEquals("short", open().read())
    }

    @Test
    fun forgetsTheSecretAndItsKey() {
        open().write(SECRET)

        open().delete()
        open().delete()

        assertNull(open().read())
        assertFalse(keystore().containsAlias("session-test"))
    }

    @Test
    fun eachNameHasItsOwnSecret() {
        open().write(SECRET)

        assertNull(open("other").read())
    }

    @Test
    fun noFileShowsTheSecretAndTheOnlyOneIsOutOfTheBackup() {
        open().write(SECRET)

        val files = File(context.applicationInfo.dataDir).walk().filter { it.isFile }.toList()

        assertTrue(files.none { "mlr_example" in it.readBytes().toString(Charsets.ISO_8859_1) })
        assertEquals(listOf(context.noBackupFilesDir), files.filter { it.name == "session-test" }.map { it.parentFile })
    }

    @Test
    fun theFileDoesNotOpenWithoutTheKeyOfTheDevice() {
        open().write(SECRET)
        val copied = File(context.noBackupFilesDir, "session-test").readBytes()

        open().delete()
        open().write("another device")
        File(context.noBackupFilesDir, "session-test").writeBytes(copied)

        assertTrue(runCatching { open().read() }.exceptionOrNull() is SecretStoreException)
    }

    private fun open(name: String = "test") = KeystoreSecretStore(context, name)

    private fun keystore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
}
