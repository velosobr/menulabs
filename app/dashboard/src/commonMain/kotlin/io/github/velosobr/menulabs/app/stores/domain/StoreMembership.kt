package io.github.velosobr.menulabs.app.stores.domain

data class StoreMembership(val id: String, val name: String, val role: StoreRole)

enum class StoreRole { OWNER, UNKNOWN }
