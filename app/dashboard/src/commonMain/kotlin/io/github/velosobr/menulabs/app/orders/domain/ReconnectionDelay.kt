package io.github.velosobr.menulabs.app.orders.domain

import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val LAST_DOUBLING = 4
private const val LARGEST_SPREAD = 1.25
private val longestGrowth = 16.seconds
private val longestWait = 30.seconds

internal class ReconnectionDelay(private val random: Random) {

    var first: Duration = 1.seconds
    private var failures = 0

    fun next(atLeast: Duration): Duration {
        val growing = minOf(first * (1 shl failures.coerceAtMost(LAST_DOUBLING)), longestGrowth)
        failures++
        return minOf(maxOf(growing, first, atLeast) * random.nextDouble(1.0, LARGEST_SPREAD), longestWait)
    }

    fun reset() {
        failures = 0
    }
}
