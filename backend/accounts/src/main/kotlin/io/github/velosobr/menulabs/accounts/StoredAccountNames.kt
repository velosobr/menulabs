package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.AccountNames
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StoredAccountNames(private val accountRepository: AccountRepository) : AccountNames {

    override fun findNames(accountIds: Set<UUID>): Map<UUID, String> =
        if (accountIds.isEmpty()) emptyMap() else accountRepository.findNames(accountIds)
}
