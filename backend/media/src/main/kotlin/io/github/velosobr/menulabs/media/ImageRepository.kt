package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ImageRepository(private val jdbcClient: JdbcClient) {

    /** Makes simultaneous uploads of the same store wait for each other. */
    fun lockStore(storeId: StoreId) {
        jdbcClient.sql(
            """
            INSERT INTO media.stores_with_images AS stores (store_id) VALUES (?)
            ON CONFLICT (store_id) DO UPDATE SET store_id = stores.store_id
            """,
        ).param(storeId.value).update()
    }

    fun countImages(storeId: StoreId): Int =
        jdbcClient.sql("SELECT count(*) FROM media.images WHERE store_id = ?").param(storeId.value).query(Int::class.java).single()

    fun insertImage(storeId: StoreId, imageId: UUID, versions: List<ImageVersion>) {
        jdbcClient.sql("INSERT INTO media.images (store_id, id) VALUES (?, ?)").params(storeId.value, imageId).update()
        versions.forEach { version ->
            jdbcClient.sql("INSERT INTO media.image_versions (store_id, image_id, width, height) VALUES (?, ?, ?, ?)")
                .params(storeId.value, imageId, version.width, version.height)
                .update()
        }
    }
}
