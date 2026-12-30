package io.github.velosobr.menulabs.accounts

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

class AccountResponse(val id: UUID, val name: String, val email: String, val stores: List<AccountStoreResponse>)

class AccountStoreResponse(val id: UUID, val role: StoreRole)

@RestController
class AccountController(
    private val accountRepository: AccountRepository,
    private val storeMemberRepository: StoreMemberRepository,
) {

    @GetMapping("/account")
    fun getAccount(@AuthenticationPrincipal token: Jwt): AccountResponse {
        val account = checkNotNull(accountRepository.findAccount(token.userId)) { "The session has no account" }
        val stores = storeMemberRepository.findMemberships(account.id).map { AccountStoreResponse(it.storeId.value, it.role) }
        return AccountResponse(account.id.value, account.name, account.email, stores)
    }
}
