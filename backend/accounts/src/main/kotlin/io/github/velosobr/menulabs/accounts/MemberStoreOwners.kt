package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.StoreOwners
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import java.util.UUID

private const val MAX_STORES_PER_ACCOUNT = 5

@Component
class MemberStoreOwners(private val storeMemberRepository: StoreMemberRepository) : StoreOwners {

    override fun addOwner(storeId: StoreId, accountId: UUID) {
        val userId = UserId(accountId)
        storeMemberRepository.lockStoresOf(userId)
        if (storeMemberRepository.countOwnedStores(userId) >= MAX_STORES_PER_ACCOUNT) {
            throw ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "STORE_LIMIT_REACHED")
        }
        storeMemberRepository.insertOwner(userId, storeId)
    }
}
