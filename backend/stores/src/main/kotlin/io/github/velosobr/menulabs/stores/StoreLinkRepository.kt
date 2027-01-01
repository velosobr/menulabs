package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreLinks
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class StoreLinkRepository(private val jdbcClient: JdbcClient) : StoreLinks {

    /** Waits for a transaction that is taking the same link. */
    fun insertLink(slug: String, storeId: StoreId): Boolean =
        jdbcClient.sql("INSERT INTO stores.links (slug, store_id) VALUES (?, ?) ON CONFLICT (slug) DO NOTHING")
            .params(slug, storeId.value)
            .update() == 1

    override fun findStoreId(slug: String): StoreId? =
        jdbcClient.sql("SELECT store_id FROM stores.links WHERE slug = ?")
            .param(slug)
            .query { row, _ -> StoreId(row.getObject("store_id", UUID::class.java)) }
            .optional()
            .orElse(null)

    fun findLinks(storeId: StoreId): Set<String> =
        jdbcClient.sql("SELECT slug FROM stores.links WHERE store_id = ?").param(storeId.value).query(String::class.java).set().filterNotNull().toSet()
}
