package io.github.velosobr.menulabs.app.stores.data.mapper

import io.github.velosobr.menulabs.app.core.data.toEnumOr
import io.github.velosobr.menulabs.app.stores.data.dto.AccountStoreDto
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.github.velosobr.menulabs.app.stores.domain.StoreRole

internal fun AccountStoreDto.toDomain() = StoreMembership(id, name, role.toEnumOr(StoreRole.UNKNOWN))
