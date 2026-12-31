package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class StoreProfileRepository(private val jdbcClient: JdbcClient) {

    fun insertProfile(profile: StoreProfile) {
        jdbcClient.sql("INSERT INTO stores.profiles (store_id, version, name, slug, currency, time_zone) VALUES (?, ?, ?, ?, ?, ?)")
            .params(profile.storeId.value, profile.version, profile.name, profile.slug, profile.currency, profile.timeZone)
            .update()
    }

    fun updateProfile(profile: StoreProfile) {
        jdbcClient.sql(
            """
            UPDATE stores.profiles
            SET version = ?, name = ?, slug = ?, brand_color = ?, logo_id = ?, cover_id = ?, whatsapp_phone = ?
            WHERE store_id = ?
            """,
        ).params(
            listOf(
                profile.version,
                profile.name,
                profile.slug,
                profile.brandColor,
                profile.logoId,
                profile.coverId,
                profile.whatsappPhone,
                profile.storeId.value,
            ),
        ).update()
    }

    fun findProfile(storeId: StoreId): StoreProfile? = queryProfile(storeId, "SELECT * FROM stores.profiles WHERE store_id = ?")

    /** Makes simultaneous edits of the same store wait for each other. */
    fun findProfileForUpdate(storeId: StoreId): StoreProfile? =
        queryProfile(storeId, "SELECT * FROM stores.profiles WHERE store_id = ? FOR UPDATE")

    private fun queryProfile(storeId: StoreId, sql: String): StoreProfile? =
        jdbcClient.sql(sql)
            .param(storeId.value)
            .query { row, _ ->
                StoreProfile(
                    storeId = storeId,
                    version = row.getInt("version"),
                    name = row.getString("name"),
                    slug = row.getString("slug"),
                    currency = row.getString("currency"),
                    timeZone = row.getString("time_zone"),
                    brandColor = row.getString("brand_color"),
                    logoId = row.getObject("logo_id", UUID::class.java),
                    coverId = row.getObject("cover_id", UUID::class.java),
                    whatsappPhone = row.getString("whatsapp_phone"),
                )
            }
            .optional()
            .orElse(null)
}
