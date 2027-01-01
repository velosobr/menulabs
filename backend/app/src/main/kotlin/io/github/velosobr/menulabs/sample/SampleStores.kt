package io.github.velosobr.menulabs.sample

import io.github.velosobr.menulabs.accounts.AccountRepository
import io.github.velosobr.menulabs.accounts.Accounts
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.stores.ProfileChange
import io.github.velosobr.menulabs.stores.StoreProfileEditor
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

private class SampleStore(id: String, val name: String, val slug: String, val brandColor: String?) {
    val id = StoreId(UUID.fromString(id))
}

// The BFF has the same stores in TemporaryStoresConfig.
private val sampleStores = listOf(
    SampleStore("b0a5a270-0000-4000-8000-000000000027", "Brasa 27", "brasa-27", brandColor = "#C62E1F"),
    SampleStore("b0a5a270-0000-4000-8000-000000000028", "Massa da Praça", "massa-da-praca", brandColor = null),
)

@Component
@Profile("local")
class SampleStores(
    private val accounts: Accounts,
    private val accountRepository: AccountRepository,
    private val storeRegistration: StoreRegistration,
    private val storeProfiles: StoreProfiles,
    private val storeProfileEditor: StoreProfileEditor,
    private val sampleSettings: SampleSettings,
    private val sampleMenu: SampleMenu,
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        createMissingStores()
        sampleStores.forEach {
            sampleSettings.saveIfNeverChanged(it.id)
            sampleMenu.createIfMissing(it.id)
        }
    }

    private fun createMissingStores() {
        val missing = sampleStores.filter { storeProfiles.findProfile(it.id) == null }
        if (missing.isEmpty()) return
        val ownerId = findOwner() ?: registerOwner()
        missing.forEach { store ->
            val created = storeRegistration.createStore(ownerId.value, store.name, store.slug, store.id)
            val brand = ProfileChange(store.name, store.slug, store.brandColor, logoId = null, coverId = null, whatsappPhone = null)
            storeProfileEditor.changeProfile(store.id, created.version, brand)
        }
    }

    private fun findOwner(): UserId? = accountRepository.findCredentials(OWNER_EMAIL)?.userId

    private fun registerOwner(): UserId {
        accounts.registerAccount("Pessoa Exemplo", OWNER_EMAIL, OWNER_PASSWORD)
        return checkNotNull(findOwner())
    }
}
