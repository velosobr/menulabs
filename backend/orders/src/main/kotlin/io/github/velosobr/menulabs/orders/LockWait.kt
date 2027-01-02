package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus
import org.springframework.jdbc.UncategorizedSQLException
import org.springframework.jdbc.core.simple.JdbcClient

// The BFF gives up after 5 seconds.
private const val MAX_WAIT = "3s"
private const val LOCK_NOT_AVAILABLE = "55P03"

/** Runs a statement that waits for another transaction. Waiting too long answers `REQUEST_IN_PROGRESS`. */
internal fun <T> JdbcClient.waitForLock(statement: JdbcClient.() -> T): T {
    limitLockWait(MAX_WAIT)
    val result = try {
        statement()
    } catch (ex: UncategorizedSQLException) {
        throw if (ex.sqlException?.sqlState == LOCK_NOT_AVAILABLE) ProblemException(HttpStatus.CONFLICT, "REQUEST_IN_PROGRESS") else ex
    }
    limitLockWait("0")
    return result
}

private fun JdbcClient.limitLockWait(limit: String) {
    sql("SELECT set_config('lock_timeout', ?, true)").param(limit).query(String::class.java).single()
}
