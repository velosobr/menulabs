package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreId
import java.util.UUID

@JvmInline
value class UserId(val value: UUID)

class Account(val id: UserId, val name: String, val email: String)

class AccountRegistered(val userId: UserId)

class Credentials(val userId: UserId, val passwordHash: String)

enum class StoreRole { OWNER }

data class StoreMembership(val storeId: StoreId, val role: StoreRole)
