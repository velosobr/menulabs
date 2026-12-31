package io.github.velosobr.menulabs.bff.limit

import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.problemOf
import org.springframework.http.HttpStatus

internal fun RequestLimit.spendOrRefuse(vararg key: String) {
    val wait = spend(*key) ?: return
    throw ProblemException(problemOf(HttpStatus.TOO_MANY_REQUESTS), retryAfterSeconds = wait.plusSeconds(1).minusNanos(1).toSeconds())
}
