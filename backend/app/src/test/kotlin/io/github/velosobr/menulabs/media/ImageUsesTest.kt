package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.IMAGE_FOLDER
import io.github.velosobr.menulabs.common.media.StoreImages
import io.github.velosobr.menulabs.common.media.UnknownImageException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.simple.JdbcClient
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.io.path.exists

class ImageUsesTest : ImagesTest() {

    @Autowired
    private lateinit var storeImages: StoreImages

    @Autowired
    private lateinit var unusedImageRemoval: UnusedImageRemoval

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    private val storeId = StoreId(store)
    private val small = picture(400, 300).encoded("jpeg")

    @Test
    fun `a module finds the images of its store as they were uploaded`() {
        val uploaded = upload(small).json(expectedStatus = 201)
        val id = UUID.fromString(uploaded["id"].asString())

        val found = storeImages.findImages(storeId, setOf(id, UUID.randomUUID())).values.single()

        assertEquals(id, found.id)
        assertEquals(
            uploaded["sources"].values().map { Triple(it["url"].asString(), it["width"].asInt(), it["height"].asInt()) },
            found.sources.map { Triple(it.url, it.width, it.height) },
        )
        assertEquals(emptyMap<Any, Any>(), storeImages.findImages(storeId, emptySet()))
    }

    @Test
    fun `the image of another store looks like one that does not exist`() {
        val own = uploadImage()
        val foreign = uploadImage(otherStore)

        val failures = listOf(foreign, UUID.randomUUID()).map { id ->
            assertThrows(UnknownImageException::class.java) { storeImages.useImages(storeId, "profile", setOf(own, id)) }.message
        }

        assertEquals(1, failures.distinct().size)
        assertEquals(emptyMap<Any, Any>(), storeImages.findImages(storeId, setOf(foreign)))
        assertEquals(emptyList<UUID>(), imagesInUse())
    }

    @Test
    fun `a refused image undoes what the module was saving`() {
        val own = uploadImage()

        assertThrows(UnknownImageException::class.java) {
            storeTransactions.inStore(storeId) {
                storeImages.useImages(storeId, "product:1", setOf(own))
                storeImages.useImages(storeId, "product:2", setOf(UUID.randomUUID()))
            }
        }

        assertEquals(emptyList<UUID>(), imagesInUse())
    }

    @Test
    fun `an image without use is removed after a day, and one in use stays`() {
        val abandoned = uploadImage()
        val used = uploadImage()
        storeImages.useImages(storeId, "profile", setOf(used))

        removeUnusedAfter(Duration.ofHours(23))
        assertTrue(isStored(abandoned) && isStored(used))

        removeUnusedAfter(Duration.ofHours(25))
        assertFalse(isStored(abandoned))
        assertTrue(isStored(used))

        removeUnusedAfter(Duration.ofDays(400))
        assertTrue(isStored(used))
    }

    @Test
    fun `a replaced image stays for a day after the exchange, not after the upload`() {
        val (old, new) = List(2) { uploadImage() }
        storeImages.useImages(storeId, "product:1", setOf(old))
        makeOlder(Duration.ofDays(30))

        storeImages.useImages(storeId, "product:1", setOf(new))

        removeUnusedAfter(Duration.ofHours(23))
        assertTrue(isStored(old))
        removeUnusedAfter(Duration.ofHours(25))
        assertFalse(isStored(old))
        assertTrue(isStored(new))
    }

    @Test
    fun `an image in two places only loses its use when it leaves both`() {
        val image = uploadImage()
        storeImages.useImages(storeId, "product:1", setOf(image))
        storeImages.useImages(storeId, "product:2", setOf(image))

        storeImages.useImages(storeId, "product:1", emptySet())
        removeUnusedAfter(Duration.ofHours(25))
        assertTrue(isStored(image))

        storeImages.useImages(storeId, "product:2", emptySet())
        removeUnusedAfter(Duration.ofHours(25))
        assertFalse(isStored(image))
    }

    @Test
    fun `an image used again in time is kept`() {
        val image = uploadImage()
        storeImages.useImages(storeId, "profile", setOf(image))
        storeImages.useImages(storeId, "profile", emptySet())

        storeImages.useImages(storeId, "profile", setOf(image))

        removeUnusedAfter(Duration.ofHours(25))
        assertTrue(isStored(image))
    }

    @Test
    fun `a failure of the storage does not bring the image back, and the next run finishes`() {
        val image = uploadImage()
        val other = uploadImage()
        val folder = IMAGE_FOLDER.resolve("$image").toFile()
        folder.setWritable(false)
        try {
            removeUnusedAfter(Duration.ofHours(25))

            assertTrue(folder.exists())
            assertFalse(isStored(other))
            assertEquals(1, countRows())
            assertThrows(UnknownImageException::class.java) { storeImages.useImages(storeId, "profile", setOf(image)) }
        } finally {
            folder.setWritable(true)
        }

        removeUnusedAfter(Duration.ofHours(1))
        assertFalse(isStored(image))
        assertEquals(0, countRows())
    }

    @Test
    fun `removed images give their place back`() {
        storeTransactions.inStore(storeId) {
            jdbcClient.sql("INSERT INTO media.images (store_id, id, removed_at) SELECT ?, gen_random_uuid(), now() FROM generate_series(1, 300)").param(store).update()
        }

        upload(small).expectStatus().isCreated
    }

    @Test
    fun `the database refuses to delete an image in use`() {
        storeImages.useImages(storeId, "profile", setOf(uploadImage()))

        assertThrows(DataIntegrityViolationException::class.java) {
            storeTransactions.inStore(storeId) { jdbcClient.sql("DELETE FROM media.images").update() }
        }
    }

    private fun uploadImage(storeId: UUID = store): UUID = UUID.fromString(upload(small, storeId).json(expectedStatus = 201)["id"].asString())

    private fun removeUnusedAfter(time: Duration) = unusedImageRemoval.removeUnusedImages(Instant.now() + time)

    private fun isStored(imageId: UUID): Boolean {
        val status = client.get().uri("/images/$imageId/320.webp").exchange().returnResult(String::class.java).status.value()
        assertEquals(IMAGE_FOLDER.resolve("$imageId").exists(), status == 200)
        return status == 200
    }

    private fun makeOlder(time: Duration) = storeTransactions.inStore(storeId) {
        jdbcClient.sql("UPDATE media.images SET created_at = created_at - make_interval(secs => ?), unused_since = unused_since - make_interval(secs => ?)")
            .params(time.toSeconds(), time.toSeconds())
            .update()
    }

    private fun imagesInUse(): List<UUID> = storeTransactions.inStore(storeId) {
        jdbcClient.sql("SELECT image_id FROM media.image_uses").query { row, _ -> row.getObject("image_id", UUID::class.java) }.list()
    }

    private fun countRows(): Int = storeTransactions.inStore(storeId) {
        jdbcClient.sql("SELECT count(*) FROM media.images").query(Int::class.java).single()
    }
}
