package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class StoreSettingsRepository(private val jdbcClient: JdbcClient, private val settingsDocuments: SettingsDocuments) {

    fun insertDefaultSettings(storeId: StoreId) {
        jdbcClient.sql("INSERT INTO stores.settings (store_id) VALUES (?)").param(storeId.value).update()
    }

    fun findSettings(storeId: StoreId): StoreSettings = checkNotNull(querySettings(storeId, "SELECT * FROM stores.settings WHERE store_id = ?"))

    /** Makes the other edits of the same store wait. Orders still read the settings. */
    fun findSettingsForUpdate(storeId: StoreId): StoreSettings? = querySettings(storeId, "SELECT * FROM stores.settings WHERE store_id = ? FOR UPDATE")

    private fun querySettings(storeId: StoreId, sql: String): StoreSettings? =
        jdbcClient.sql(sql)
            .param(storeId.value)
            .query { row, _ ->
                StoreSettings(
                    paused = row.getBoolean("paused"),
                    hoursVersion = row.getInt("hours_version"),
                    hours = settingsDocuments.readHours(row.getString("hours")),
                    fulfillmentVersion = row.getInt("fulfillment_version"),
                    fulfillment = settingsDocuments.readFulfillment(row.getString("fulfillment")),
                    paymentVersion = row.getInt("payment_version"),
                    payment = settingsDocuments.readPayment(row.getString("payment")),
                )
            }
            .optional()
            .orElse(null)

    fun updatePause(storeId: StoreId, paused: Boolean) {
        jdbcClient.sql("UPDATE stores.settings SET paused = ? WHERE store_id = ?").params(paused, storeId.value).update()
    }

    /** Returns false when [version] is no longer the current one. */
    fun updateHours(storeId: StoreId, version: Int, hours: List<OpeningHours>): Boolean =
        jdbcClient.sql(
            """
            UPDATE stores.settings SET hours_version = hours_version + 1, hours = CAST(? AS jsonb)
            WHERE store_id = ? AND hours_version = ?
            """,
        ).params(settingsDocuments.writeHours(hours), storeId.value, version).update() == 1

    /** Returns false when [version] is no longer the current one. */
    fun updateFulfillment(storeId: StoreId, version: Int, fulfillment: FulfillmentSettings): Boolean =
        jdbcClient.sql(
            """
            UPDATE stores.settings SET fulfillment_version = fulfillment_version + 1, fulfillment = CAST(? AS jsonb)
            WHERE store_id = ? AND fulfillment_version = ?
            """,
        ).params(settingsDocuments.writeFulfillment(fulfillment), storeId.value, version).update() == 1

    /** Returns false when [version] is no longer the current one. */
    fun updatePayment(storeId: StoreId, version: Int, payment: PaymentSettings): Boolean =
        jdbcClient.sql(
            """
            UPDATE stores.settings SET payment_version = payment_version + 1, payment = CAST(? AS jsonb)
            WHERE store_id = ? AND payment_version = ?
            """,
        ).params(settingsDocuments.writePayment(payment), storeId.value, version).update() == 1
}
