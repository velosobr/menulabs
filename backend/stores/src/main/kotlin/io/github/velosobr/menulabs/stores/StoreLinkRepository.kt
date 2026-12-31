package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class StoreLinkRepository(private val jdbcClient: JdbcClient) {

    /** Waits for a transaction that is taking the same link. */
    fun insertLink(slug: String, storeId: StoreId): Boolean =
        jdbcClient.sql("INSERT INTO stores.links (slug, store_id) VALUES (?, ?) ON CONFLICT (slug) DO NOTHING")
            .params(slug, storeId.value)
            .update() == 1
}
