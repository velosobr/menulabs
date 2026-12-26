package io.github.velosobr.menulabs.app.stores.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class AccountDto(val stores: List<AccountStoreDto>)

@Serializable
internal data class AccountStoreDto(val id: String, val name: String, val role: String)
