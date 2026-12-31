package io.github.velosobr.menulabs.bff.backend

import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.service.annotation.GetExchange

interface BackendAccountApi {

    @GetExchange("/account")
    fun getAccount(@RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String): BackendAccount
}

data class BackendAccount(val id: String, val name: String, val email: String, val stores: List<BackendAccountStore>)

data class BackendAccountStore(val id: String, val name: String?, val role: String)
