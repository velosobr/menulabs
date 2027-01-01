package io.github.velosobr.menulabs.common.access

import java.util.UUID

interface AccountSupport {

    fun findAccountId(email: String): UUID?

    /** Call it in a transaction. The link goes to the mailbox after the commit, and nobody else sees it. */
    fun sendRecoveryLink(email: String)

    /** Warns the current address. The change can only finish after 3 days, and a new password cancels it. */
    fun startEmailChange(accountId: UUID, newEmail: String)

    /** Ends every session, and sends a recovery link to the new address. */
    fun finishEmailChange(accountId: UUID)

    fun cancelEmailChange(accountId: UUID)
}
