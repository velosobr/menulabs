package io.github.velosobr.menulabs.media

import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.util.UUID

interface ImageFiles {

    fun saveVersion(imageId: UUID, version: ImageVersion)

    fun findVersion(imageId: UUID, width: Int): ByteArray?
}

class FolderImageFiles(private val folder: Path) : ImageFiles {

    init {
        Files.createDirectories(folder)
        check(Files.isWritable(folder)) { "The folder of the images cannot be written" }
    }

    override fun saveVersion(imageId: UUID, version: ImageVersion) {
        val file = fileOf(imageId, version.width)
        Files.createDirectories(file.parent)
        Files.write(file, version.content)
    }

    override fun findVersion(imageId: UUID, width: Int): ByteArray? =
        try {
            Files.readAllBytes(fileOf(imageId, width))
        } catch (_: NoSuchFileException) {
            null
        }

    private fun fileOf(imageId: UUID, width: Int): Path = folder.resolve("$imageId").resolve("$width.webp")
}
