package io.github.velosobr.menulabs.app.stores.domain

import io.github.velosobr.menulabs.app.core.domain.ApiResult

interface AccountDataSource {
    suspend fun getStores(): ApiResult<List<StoreMembership>>
}
