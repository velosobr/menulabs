package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.secret.DesktopSystem
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val REFUSED = 3

fun main(arguments: Array<String>) {
    val (folder, name) = arguments
    if (SingleInstance.acquire(Path.of(folder), name) == null) kotlin.system.exitProcess(REFUSED)
}

class SingleInstanceTest {

    @TempDir
    lateinit var folder: Path

    @Test
    fun `another process does not open while the first one is open`() {
        val first = SingleInstance.acquire(folder, "a")

        assertNotNull(first)
        assertEquals(REFUSED, openInAnotherProcess("a"))
        assertEquals(0, openInAnotherProcess("b"))

        first?.close()
        assertEquals(0, openInAnotherProcess("a"))
    }

    @Test
    fun `the same process has it only once`() {
        SingleInstance.acquire(folder, "a").use {
            assertNull(SingleInstance.acquire(folder, "a"))
        }
    }

    @Test
    fun `a folder that cannot be written does not stop the app`() {
        val file = Files.createFile(folder.resolve("file"))

        assertNotNull(SingleInstance.acquire(file.resolve("inside"), "a"))
    }

    @Test
    fun `each system has its own folder`() {
        assertEquals(Path.of("/home/ana/Library/Application Support/MenuLabs"), appFolder(DesktopSystem.MACOS, "/home/ana", emptyMap()))
        assertEquals(Path.of("/local/MenuLabs"), appFolder(DesktopSystem.WINDOWS, "/home/ana", mapOf("LOCALAPPDATA" to "/local")))
        assertEquals(Path.of("/home/ana/.local/state/menulabs"), appFolder(DesktopSystem.LINUX, "/home/ana", emptyMap()))
        assertEquals(Path.of("/state/menulabs"), appFolder(DesktopSystem.LINUX, "/home/ana", mapOf("XDG_STATE_HOME" to "/state")))
    }

    private fun openInAnotherProcess(name: String): Int = ProcessBuilder(
        Path.of(System.getProperty("java.home"), "bin", "java").toString(),
        "-cp", System.getProperty("java.class.path"), "io.github.velosobr.menulabs.app.SingleInstanceTestKt", folder.toString(), name,
    ).inheritIO().start().waitFor()
}
