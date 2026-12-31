package io.github.velosobr.menulabs.sample

import io.github.velosobr.menulabs.accounts.AccountRepository
import io.github.velosobr.menulabs.accounts.Accounts
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.stores.StoreProfiles
import io.github.velosobr.menulabs.stores.StoreRegistration
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import java.util.UUID

// Local development only. Never reuse these credentials anywhere else.
private const val OWNER_EMAIL = "dono@example.com"
private const val OWNER_PASSWORD = "example-password"

private class SampleStore(id: String, val name: String, val slug: String) {
    val id = StoreId(UUID.fromString(id))
}

// The BFF has the same stores in TemporaryStoresConfig.
private val sampleStores = listOf(
    SampleStore("b0a5a270-0000-4000-8000-000000000027", "Brasa 27", "brasa-27"),
    SampleStore("b0a5a270-0000-4000-8000-000000000028", "Massa da Praça", "massa-da-praca"),
)

@Component
@Profile("local")
class SampleStores(
    private val accounts: Accounts,
    private val accountRepository: AccountRepository,
    private val storeRegistration: StoreRegistration,
    private val storeProfiles: StoreProfiles,
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val missing = sampleStores.filter { storeProfiles.findProfile(it.id) == null }
        if (missing.isEmpty()) return
        val ownerId = findOwner() ?: registerOwner()
        missing.forEach { storeRegistration.createStore(ownerId.value, it.name, it.slug, it.id) }
    }

    private fun findOwner(): UserId? = accountRepository.findCredentials(OWNER_EMAIL)?.userId

    private fun registerOwner(): UserId {
        accounts.registerAccount("Pessoa Exemplo", OWNER_EMAIL, OWNER_PASSWORD)
        return checkNotNull(findOwner())
    }
}
