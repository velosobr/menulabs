package io.github.velosobr.menulabs.media

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID

class MediaConfigTest {

    private val config = MediaConfig()

    @Test
    fun `the backend does not start without a folder and a public address`() {
        val withoutFolder = assertThrows(IllegalStateException::class.java) { config.imageFiles(MediaProperties()) }
        val withoutAddress = assertThrows(IllegalStateException::class.java) { config.imageAddresses(MediaProperties()) }

        assertTrue("MENULABS_MEDIA_DIRECTORY" in withoutFolder.message.orEmpty())
        assertTrue("MENULABS_MEDIA_PUBLIC_URL" in withoutAddress.message.orEmpty())
    }

    @Test
    fun `the address of an image starts with the public one`() {
        val id = UUID.randomUUID()

        listOf("https://menulabs.example", "https://menulabs.example/").forEach { publicUrl ->
            assertEquals("https://menulabs.example/images/$id/320.webp", config.imageAddresses(MediaProperties(publicUrl = publicUrl)).urlOf(id, 320))
        }
    }

    @Test
    fun `the images survive a restart`(@TempDir folder: Path) {
        val properties = MediaProperties(directory = "$folder/new/images")
        val id = UUID.randomUUID()

        config.imageFiles(properties).saveVersion(id, ImageVersion(320, 240, byteArrayOf(1, 2)))

        assertArrayEquals(byteArrayOf(1, 2), config.imageFiles(properties).findVersion(id, 320))
        assertNull(config.imageFiles(properties).findVersion(id, 640))
        assertNull(config.imageFiles(properties).findVersion(UUID.randomUUID(), 320))
    }
}
