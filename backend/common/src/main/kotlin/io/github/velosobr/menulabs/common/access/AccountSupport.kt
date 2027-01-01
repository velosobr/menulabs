package io.github.velosobr.menulabs.common.access

import java.util.UUID

interface AccountSupport {

    fun findAccountId(email: String): UUID?

    /** Call it in a transaction. The link goes to the mailbox after the commit, and nobody else sees it. */
    fun sendRecoveryLink(email: String)
}
