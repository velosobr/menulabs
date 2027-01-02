package io.github.velosobr.menulabs.common.access

import java.util.UUID

fun interface AccountNames {

    /** Deleted accounts are not in the answer. Who asks must already know that the caller may see these people. */
    fun findNames(accountIds: Set<UUID>): Map<UUID, String>
}
