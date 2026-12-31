package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.IMAGE_FOLDER
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import java.net.URI
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.concurrent.thread
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readBytes

class ImageUploadTest : ImagesTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var imageRepository: ImageRepository

    @Test
    fun `an accepted photo is described as in the contract and read by anyone`() {
        val image = upload(photo).json(expectedStatus = 201)

        val id = image["id"].asString()
        assertEquals(setOf("id", "sources"), image.propertyNames().toSet())
        assertEquals(
            listOf(320 to 240, 640 to 480, 960 to 720, 1280 to 960),
            image["sources"].values().map { it["width"].asInt() to it["height"].asInt() },
        )
        image["sources"].values().forEach { source ->
            val width = source["width"].asInt()
            assertEquals("https://menulabs.example/images/$id/$width.webp", source["url"].asString())
            val answer = client.get().uri(URI(source["url"].asString()).path).exchange().expectStatus().isOk
                .expectHeader().contentType("image/webp")
                .expectHeader().valueEquals(HttpHeaders.CACHE_CONTROL, "max-age=31536000, public, immutable")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectBody(ByteArray::class.java).returnResult().responseBody
            assertEquals(width, read(checkNotNull(answer)).width)
            assertArrayEquals(IMAGE_FOLDER.resolve(id).resolve("$width.webp").readBytes(), answer)
        }
        assertEquals(4, IMAGE_FOLDER.resolve(id).listDirectoryEntries().size)
    }

    @Test
    fun `the name and the type sent by the client do not decide`() {
        upload(photo, fileName = "../../report.html").json(expectedStatus = 201)
        assertRefused("IMAGE_INVALID", 422, "<html><script>alert(1)</script></html>".toByteArray())
        assertRefused("IMAGE_INVALID", 422, pngThatClaims(30_000, 30_000))
    }

    @Test
    fun `a file above 15 MB is refused, and one below it is read`() {
        val megabyte = 1024 * 1024
        assertRefused("CONTENT_TOO_LARGE", 413, photo + ByteArray(15 * megabyte))
        assertRefused("CONTENT_TOO_LARGE", 413, ByteArray(25 * megabyte))
        upload(photo + ByteArray(15 * megabyte - photo.size)).json(expectedStatus = 201)
    }

    @Test
    fun `a request without the file is refused`() {
        client.post().uri("/stores/$store/images").headers { it.setBearerAuth(ownerToken) }
            .contentType(MediaType.APPLICATION_JSON).body("{}").exchange().expectStatus().isEqualTo(415)
        assertEquals(0, countImages(store))
    }

    @Test
    fun `simultaneous uploads do not cross the limit, and another store still has room`() {
        insertImages(store, 298)

        val statuses = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(5) { executor.submit<Int> { upload(photo).returnResult(String::class.java).status.value() } }.map { it.get() }
        }

        assertEquals(listOf(201, 201, 422, 422, 422), statuses.sorted())
        assertEquals(300, countImages(store))
        assertRefused("IMAGE_LIMIT_REACHED", 422, photo, expectedImages = 300)
        upload(photo, otherStore).json(expectedStatus = 201)
    }

    @Test
    fun `the last place of a store is not taken twice`() {
        insertImages(store, 299)
        val firstIsSaving = CountDownLatch(1)
        val first = thread {
            storeTransactions.inStore(StoreId(store)) {
                imageRepository.lockStore(StoreId(store))
                imageRepository.insertImage(StoreId(store), UUID.randomUUID(), emptyList())
                firstIsSaving.countDown()
                Thread.sleep(2_000)
            }
        }
        firstIsSaving.await()

        val second = upload(picture(10, 10).encoded("png")).json(expectedStatus = 422)
        first.join()

        assertEquals("IMAGE_LIMIT_REACHED", second["code"].asString())
        assertEquals(300, countImages(store))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "/images/5b1c0f0e-0000-4000-8000-000000000000/320.webp",
            "/images/{id}/321.webp",
            "/images/{id}/320.jpg",
            "/images/{id}/320",
            "/images/{id}",
            "/images/{id}/99999999999.webp",
            "/images/not-an-id/320.webp",
            "/images",
        ],
    )
    fun `an unknown address answers 404 and is not kept`(path: String) {
        val id = upload(photo).json(expectedStatus = 201)["id"].asString()

        val answer = client.get().uri(URI("$baseUrl${path.replace("{id}", id)}")).exchange().returnResult(String::class.java)

        assertEquals(404, answer.status.value())
        assertTrue("no-store" in answer.responseHeaders.cacheControl.orEmpty()) { "${answer.responseHeaders}" }
    }

    private fun assertRefused(code: String, status: Int, content: ByteArray, expectedImages: Int = countImages(store)) {
        val files = IMAGE_FOLDER.listDirectoryEntries().size

        assertEquals(code, upload(content).json(status)["code"].asString())

        assertEquals(expectedImages, countImages(store))
        assertEquals(files, IMAGE_FOLDER.listDirectoryEntries().size)
    }

    private fun countImages(storeId: UUID): Int = storeTransactions.inStore(StoreId(storeId)) {
        jdbcClient.sql("SELECT count(*) FROM media.images").query(Int::class.java).single()
    }

    private fun insertImages(storeId: UUID, count: Int) = storeTransactions.inStore(StoreId(storeId)) {
        jdbcClient.sql("INSERT INTO media.images (store_id, id) SELECT ?, gen_random_uuid() FROM generate_series(1, ?)").params(storeId, count).update()
    }
}
