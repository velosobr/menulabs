package io.github.velosobr.menulabs.bff.dashboard

import io.github.velosobr.menulabs.bff.backend.BackendAccountApi
import io.github.velosobr.menulabs.bff.store.Stores
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

data class AccountResponse(val id: String, val name: String, val email: String, val stores: List<AccountStoreResponse>)

data class AccountStoreResponse(val id: String, val name: String, val role: String)

@RestController
class AccountController(private val backendAccountApi: BackendAccountApi, private val stores: Stores) {

    @GetMapping("/api/account")
    fun getAccount(accessToken: AccessToken): AccountResponse {
        val account = backendAccountApi.getAccount(accessToken.authorization)
        // TODO(be-store-profile): use only the name of the backend.
        val named = account.stores.mapNotNull { store ->
            val name = store.name ?: stores.findById(store.id)?.profile?.name
            name?.let { AccountStoreResponse(store.id, it, store.role) }
        }
        return AccountResponse(account.id, account.name, account.email, named)
    }
}
