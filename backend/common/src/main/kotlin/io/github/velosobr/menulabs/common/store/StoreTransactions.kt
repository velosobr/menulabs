package io.github.velosobr.menulabs.common.store

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@Component
class StoreTransactions(transactionManager: PlatformTransactionManager, private val jdbcClient: JdbcClient) {

    private val transactionTemplate = TransactionTemplate(transactionManager)

    fun <T> inStore(storeId: StoreId, block: () -> T): T = transactionTemplate.execute { transaction ->
        if (transaction.isNewTransaction) {
            defineStore(storeId)
        } else {
            check(isCurrentStore(storeId)) { "The current transaction does not belong to this store" }
        }
        block()
    }

    private fun defineStore(storeId: StoreId) {
        jdbcClient.sql("SELECT set_config('menulabs.store_id', ?, true)")
            .param(storeId.value.toString())
            .query(String::class.java)
            .single()
    }

    private fun isCurrentStore(storeId: StoreId): Boolean =
        jdbcClient.sql("SELECT coalesce(current_setting('menulabs.store_id', true), '') = ?")
            .param(storeId.value.toString())
            .query(Boolean::class.java)
            .single()
}
