package io.github.velosobr.menulabs.app.stores.data

import io.github.velosobr.menulabs.app.core.data.requestJson
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.map
import io.github.velosobr.menulabs.app.stores.data.dto.AccountDto
import io.github.velosobr.menulabs.app.stores.data.mapper.toDomain
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.ktor.client.HttpClient

internal class KtorAccountDataSource(private val client: HttpClient) : AccountDataSource {

    override suspend fun getStores(): ApiResult<List<StoreMembership>> =
        client.requestJson<AccountDto>("account").map { account -> account.stores.map { it.toDomain() } }
}
