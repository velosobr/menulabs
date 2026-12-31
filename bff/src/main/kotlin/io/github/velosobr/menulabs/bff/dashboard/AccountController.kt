package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendAccountApi
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

data class AccountResponse(val id: String, val name: String, val email: String, val stores: List<AccountStoreResponse>)

data class AccountStoreResponse(val id: String, val name: String, val role: String)

@RestController
class AccountController(private val backendAccountApi: BackendAccountApi) {

    @GetMapping("/api/account")
    fun getAccount(accessToken: AccessToken): AccountResponse {
        val account = backendAccountApi.getAccount(accessToken.authorization)
        return AccountResponse(account.id, account.name, account.email, account.stores.map { AccountStoreResponse(it.id, it.name, it.role) })
    }
}
