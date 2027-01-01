package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_EMAIL
import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.accounts.AdministratorConfig
import io.github.velosobr.menulabs.accounts.AdministratorProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import java.util.UUID

class AdministratorPropertiesTest {

    private val runner = ApplicationContextRunner().withUserConfiguration(AdministratorConfig::class.java)

    @Test
    fun `nobody is an administrator until someone is listed`() {
        assertEquals(emptySet<UUID>(), administratorsWith(""))
        assertEquals(setOf(ADMINISTRATOR_ID), administratorsWith("$ADMINISTRATOR_ID"))
        assertEquals(2, administratorsWith("$ADMINISTRATOR_ID, ${UUID.randomUUID()}").size)
    }

    @Test
    fun `the backend does not start with an e-mail in the place of an ID`() {
        runner.withPropertyValues("menulabs.admin.account-ids=$ADMINISTRATOR_EMAIL").run { assertNotNull(it.startupFailure) }
    }

    private fun administratorsWith(value: String): Set<UUID> {
        var found = emptySet<UUID>()
        runner.withPropertyValues("menulabs.admin.account-ids=$value").run { found = it.getBean(AdministratorProperties::class.java).accountIds }
        return found
    }
}
