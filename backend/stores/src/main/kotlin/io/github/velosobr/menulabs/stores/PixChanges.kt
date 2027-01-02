package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.access.AccountNames
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.sql.ResultSet
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val MAX_CHANGES = 50

/** `keyChanged` is false when only the receiver or the city changed. */
data class PixChange(val at: Instant, val accountId: UUID, val previousKey: PixKeyHint?, val key: PixKeyHint?, val keyChanged: Boolean)

/** A part of the key. The whole one never goes to the record. */
data class PixKeyHint(val type: PixKeyType, val hint: String)

@Repository
class PixChangeRepository(private val jdbcClient: JdbcClient) {

    /** Call it in the transaction that changes the payment. */
    fun insertChange(storeId: StoreId, paymentVersion: Int, accountId: UUID, previous: PixKey?, current: PixKey?) {
        jdbcClient.sql(
            """
            INSERT INTO stores.pix_changes (store_id, payment_version, account_id, from_type, from_hint, to_type, to_hint, key_changed)
            VALUES (:storeId, :paymentVersion, :accountId, :fromType, :fromHint, :toType, :toHint, :keyChanged)
            """,
        )
            .param("storeId", storeId.value)
            .param("paymentVersion", paymentVersion)
            .param("accountId", accountId)
            .param("fromType", previous?.type?.name)
            .param("fromHint", previous?.hint)
            .param("toType", current?.type?.name)
            .param("toHint", current?.hint)
            .param("keyChanged", previous != current)
            .update()
    }

    fun findLatestChanges(storeId: StoreId): List<PixChange> =
        jdbcClient.sql("SELECT * FROM stores.pix_changes WHERE store_id = ? ORDER BY payment_version DESC LIMIT $MAX_CHANGES")
            .param(storeId.value)
            .query { row, _ ->
                PixChange(
                    at = row.getObject("changed_at", OffsetDateTime::class.java).toInstant(),
                    accountId = row.getObject("account_id", UUID::class.java),
                    previousKey = row.toHint("from"),
                    key = row.toHint("to"),
                    keyChanged = row.getBoolean("key_changed"),
                )
            }
            .list()

    private fun ResultSet.toHint(side: String): PixKeyHint? =
        getString("${side}_type")?.let { PixKeyHint(PixKeyType.valueOf(it), getString("${side}_hint")) }
}

data class PixChangesResponse(val changes: List<PixChangeResponse>)

/** `actorName` is null after the account was deleted. */
data class PixChangeResponse(val at: Instant, val actorName: String?, val previousKey: PixKeyHint?, val key: PixKeyHint?, val keyChanged: Boolean)

@RestController
class PixChangeController(
    private val storeTransactions: StoreTransactions,
    private val pixChangeRepository: PixChangeRepository,
    private val accountNames: AccountNames,
) {

    /** The latest 50 changes of the Pix account, the newest first. */
    @GetMapping("/stores/{storeId}/pix-changes")
    fun getPixChanges(@PathVariable storeId: UUID): PixChangesResponse {
        val changes = storeTransactions.inStore(StoreId(storeId)) { pixChangeRepository.findLatestChanges(StoreId(storeId)) }
        val names = accountNames.findNames(changes.map { it.accountId }.toSet())
        return PixChangesResponse(changes.map { PixChangeResponse(it.at, names[it.accountId], it.previousKey, it.key, it.keyChanged) })
    }
}
