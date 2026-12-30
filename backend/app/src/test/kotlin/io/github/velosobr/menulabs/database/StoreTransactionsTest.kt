package io.github.velosobr.menulabs.database

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class StoreTransactionsTest : BackendTest() {

    @Autowired
    private lateinit var storeTransactions: StoreTransactions

    @Autowired
    private lateinit var transactionManager: PlatformTransactionManager

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    private val store = StoreId(UUID.randomUUID())
    private val otherStore = StoreId(UUID.randomUUID())

    @BeforeEach
    fun createOneOrderPerStore() {
        listOf(store, otherStore).forEach { storeTransactions.inStore(it) { insertOrder(it, "first") } }
    }

    @Test
    fun `the store does not survive in the connection returned to the pool`() {
        val used = storeTransactions.inStore(store) { connectionId() }

        assertEquals(used, connectionId())
        assertThrows(DataAccessException::class.java) { storesOfOrders() }
    }

    @Test
    fun `the store does not survive a rollback`() {
        assertThrows(IllegalStateException::class.java) {
            storeTransactions.inStore(store) {
                insertOrder(store, "second")
                error("rollback")
            }
        }

        assertThrows(DataAccessException::class.java) { storesOfOrders() }
        assertEquals(1, storeTransactions.inStore(store) { storesOfOrders() }.size)
    }

    @Test
    fun `a transaction without a store fails, even to read`() {
        val readOnly = TransactionTemplate(transactionManager).apply { isReadOnly = true }

        assertThrows(DataAccessException::class.java) { readOnly.execute { storesOfOrders() } }
        assertThrows(DataAccessException::class.java) { TransactionTemplate(transactionManager).execute { insertOrder(store, "second") } }
    }

    @Test
    fun `a nested call joins the transaction of the same store`() {
        assertThrows(IllegalStateException::class.java) {
            storeTransactions.inStore(store) {
                storeTransactions.inStore(store) { insertOrder(store, "second") }
                error("rollback")
            }
        }

        assertEquals(1, storeTransactions.inStore(store) { storesOfOrders() }.size)
    }

    @Test
    fun `a transaction never changes store`() {
        assertThrows(IllegalStateException::class.java) {
            storeTransactions.inStore(store) { storeTransactions.inStore(otherStore) { storesOfOrders() } }
        }
        assertThrows(IllegalStateException::class.java) {
            TransactionTemplate(transactionManager).execute { storeTransactions.inStore(store) { storesOfOrders() } }
        }
    }

    @Test
    fun `a separate transaction does not inherit the store`() {
        val separate = TransactionTemplate(transactionManager).apply { propagationBehavior = PROPAGATION_REQUIRES_NEW }

        storeTransactions.inStore(store) {
            assertThrows(DataAccessException::class.java) { separate.execute { storesOfOrders() } }
            assertEquals(listOf(store.value), storesOfOrders())
        }
    }

    @Test
    fun `work after the commit has no store`() {
        var failure: Throwable? = null
        storeTransactions.inStore(store) {
            TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
                override fun afterCommit() {
                    failure = runCatching { storeTransactions.inStore(store) { storesOfOrders() } }.exceptionOrNull()
                }
            })
        }

        assertEquals(IllegalStateException::class.java, failure?.javaClass)
    }

    @Test
    fun `concurrent virtual threads share the pool without mixing stores`() {
        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val results = (1..20).map { index ->
                val current = if (index % 2 == 0) store else otherStore
                current.value to executor.submit(
                    Callable { (1..20).flatMap { storeTransactions.inStore(current) { storesOfOrders() } } },
                )
            }

            results.forEach { (expected, seen) -> assertEquals(List(20) { expected }, seen.get()) }
        }
    }

    private fun connectionId(): Int = jdbcClient.sql("SELECT pg_backend_pid()").query(Int::class.java).single()

    private fun storesOfOrders(): List<UUID> = jdbcClient.sql("SELECT store_id FROM sample.orders").query(UUID::class.java).list().filterNotNull()

    private fun insertOrder(storeId: StoreId, customer: String) {
        jdbcClient.sql("INSERT INTO sample.orders (store_id, id, customer) VALUES (?, gen_random_uuid(), ?)")
            .params(storeId.value, customer)
            .update()
    }
}
