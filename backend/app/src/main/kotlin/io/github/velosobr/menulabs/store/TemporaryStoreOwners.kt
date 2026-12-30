package io.github.velosobr.menulabs.store

import io.github.velosobr.menulabs.accounts.AccountRegistered
import io.github.velosobr.menulabs.accounts.StoreMemberRepository
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.context.annotation.Profile
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import java.util.UUID

// The sample stores of the BFF.
private val sampleStores = listOf("b0a5a270-0000-4000-8000-000000000027", "b0a5a270-0000-4000-8000-000000000028")

// TODO(be-store-profile): remove when an account can create its store.
@Component
@Profile("local")
class TemporaryStoreOwners(private val storeMemberRepository: StoreMemberRepository) {

    @EventListener
    fun giveSampleStores(event: AccountRegistered) {
        sampleStores.forEach { storeMemberRepository.insertOwner(event.userId, StoreId(UUID.fromString(it))) }
    }
}
