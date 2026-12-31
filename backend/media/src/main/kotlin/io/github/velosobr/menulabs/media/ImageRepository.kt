package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneOffset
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
        jdbcClient.sql("SELECT count(*) FROM media.images WHERE store_id = ? AND removed_at IS NULL")
            .param(storeId.value).query(Int::class.java).single()

    fun findImages(storeId: StoreId, imageIds: Set<UUID>): Set<UUID> {
        if (imageIds.isEmpty()) return emptySet()
        return jdbcClient.sql("SELECT id FROM media.images WHERE store_id = :storeId AND id IN (:imageIds) AND removed_at IS NULL")
            .param("storeId", storeId.value)
            .param("imageIds", imageIds)
            .query(UUID::class.java)
            .list()
            .filterNotNull()
            .toSet()
    }

    fun insertImage(storeId: StoreId, imageId: UUID, versions: List<ImageVersion>) {
        jdbcClient.sql("INSERT INTO media.images (store_id, id) VALUES (?, ?)").params(storeId.value, imageId).update()
        versions.forEach { version ->
            jdbcClient.sql("INSERT INTO media.image_versions (store_id, image_id, width, height) VALUES (?, ?, ?, ?)")
                .params(storeId.value, imageId, version.width, version.height)
                .update()
        }
    }

    fun findVersions(storeId: StoreId, imageIds: Set<UUID>): List<StoredVersion> {
        if (imageIds.isEmpty()) return emptyList()
        return jdbcClient.sql("SELECT * FROM media.image_versions WHERE store_id = :storeId AND image_id IN (:imageIds) ORDER BY width")
            .param("storeId", storeId.value)
            .param("imageIds", imageIds)
            .query { row, _ -> StoredVersion(row.getObject("image_id", UUID::class.java), row.getInt("width"), row.getInt("height")) }
            .list()
    }

    fun replaceUses(storeId: StoreId, usedBy: String, imageIds: Set<UUID>) {
        jdbcClient.sql("DELETE FROM media.image_uses WHERE store_id = ? AND used_by = ?").params(storeId.value, usedBy).update()
        imageIds.forEach { imageId ->
            jdbcClient.sql("INSERT INTO media.image_uses (store_id, used_by, image_id) VALUES (?, ?, ?)")
                .params(storeId.value, usedBy, imageId)
                .update()
        }
        jdbcClient.sql(
            """
            UPDATE media.images i SET unused_since = CASE WHEN in_use THEN NULL ELSE now() END
            FROM (
                SELECT id, EXISTS (SELECT FROM media.image_uses u WHERE u.store_id = images.store_id AND u.image_id = images.id) AS in_use
                FROM media.images images WHERE store_id = :storeId
            ) current
            WHERE i.store_id = :storeId AND i.id = current.id AND in_use = (unused_since IS NOT NULL)
            """,
        ).param("storeId", storeId.value).update()
    }

    fun findStoresWithImages(): List<StoreId> =
        jdbcClient.sql("SELECT store_id FROM media.stores_with_images").query { row, _ -> StoreId(row.getObject("store_id", UUID::class.java)) }.list()

    /** A marked image cannot be used again, even if deleting its files fails. */
    fun markUnusedImages(storeId: StoreId, unusedBefore: Instant) {
        jdbcClient.sql("UPDATE media.images SET removed_at = now() WHERE store_id = ? AND unused_since < ? AND removed_at IS NULL")
            .params(storeId.value, unusedBefore.atOffset(ZoneOffset.UTC))
            .update()
    }

    fun findMarkedImages(storeId: StoreId): List<UUID> =
        jdbcClient.sql("SELECT id FROM media.images WHERE store_id = ? AND removed_at IS NOT NULL")
            .param(storeId.value)
            .query { row, _ -> row.getObject("id", UUID::class.java) }
            .list()

    fun deleteImage(storeId: StoreId, imageId: UUID) {
        jdbcClient.sql("DELETE FROM media.images WHERE store_id = ? AND id = ?").params(storeId.value, imageId).update()
    }
}

class StoredVersion(val imageId: UUID, val width: Int, val height: Int)
