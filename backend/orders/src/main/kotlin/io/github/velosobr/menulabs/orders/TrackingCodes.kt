package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID

private const val RANDOM_BYTES = 16

private val random = SecureRandom()

internal fun newTrackingCode(): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(RANDOM_BYTES).also(random::nextBytes))

internal fun sha256(text: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())

/** Any transaction reads this table, so it only has the hash of each code. */
@Repository
class TrackingCodeRepository(private val jdbcClient: JdbcClient) {

    fun insertCode(code: String, storeId: StoreId) {
        jdbcClient.sql("INSERT INTO orders.tracking_codes (code_hash, store_id) VALUES (?, ?)").params(sha256(code), storeId.value).update()
    }

    fun findStoreId(code: String): StoreId? =
        jdbcClient.sql("SELECT store_id FROM orders.tracking_codes WHERE code_hash = ?")
            .param(sha256(code))
            .query { row, _ -> StoreId(row.getObject("store_id", UUID::class.java)) }
            .optional()
            .orElse(null)
}
