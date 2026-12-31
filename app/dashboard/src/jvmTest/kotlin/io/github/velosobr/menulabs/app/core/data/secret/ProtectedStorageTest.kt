package io.github.velosobr.menulabs.app.core.data.secret

import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes
import kotlin.io.path.walk
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val SECRET = """{"refreshToken":"mlr_example","storeId":"açaí"}"""

/** Uses the protected storage of the computer that runs it. */
@Tag("protected-storage")
class ProtectedStorageTest {

    @TempDir
    lateinit var folder: Path

    private val name = "https://${UUID.randomUUID()}.example.com/api"
    private val otherName = "$name/other"

    @AfterEach
    fun tearDown() = listOf(name, otherName).forEach { open(it).delete() }

    @Test
    fun `keeps the secret for the next time the app opens`() {
        assertNull(open().read())

        open().write(SECRET)

        assertEquals(SECRET, open().read())
        println("${System.getProperty("os.name")} ${System.getProperty("os.version")}: ${open()::class.simpleName} stored, read and deleted a secret")
    }

    @Test
    fun `replaces the secret`() {
        open().write(SECRET)
        open().write("$SECRET, but longer")
        open().write("short")

        assertEquals("short", open().read())
    }

    @Test
    fun `forgets the secret, also when there is none`() {
        open().write(SECRET)

        open().delete()
        open().delete()

        assertNull(open().read())
    }

    @Test
    fun `each address of the API has its own secret`() {
        open().write(SECRET)

        assertNull(open(otherName).read())

        open(otherName).write("other")
        open(otherName).delete()
        assertEquals(SECRET, open().read())
    }

    @Test
    fun `leaves no file that shows the secret`() {
        open().write(SECRET)

        val files = folder.walk().filter { it.isRegularFile() }.toList()

        assertEquals(if (DesktopSystem.current() == DesktopSystem.WINDOWS) 1 else 0, files.size)
        assertTrue(files.none { "mlr_example" in it.readBytes().toString(Charsets.ISO_8859_1) })
    }

    @Test
    fun `a changed file does not open`() {
        if (DesktopSystem.current() != DesktopSystem.WINDOWS) return
        open().write(SECRET)
        val file = folder.walk().single { it.isRegularFile() }.toFile()
        file.writeBytes(file.readBytes().also { it[it.size / 2] = (it[it.size / 2] + 1).toByte() })

        assertFalse(runCatching { open().read() }.isSuccess)
    }

    private fun open(name: String = this.name) = createSecretStore(name, folder)
}
