package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_EMAIL
import io.github.velosobr.menulabs.stores.StoresTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.jdbc.core.simple.JdbcClient
import tools.jackson.databind.JsonNode

abstract class AdminTest : StoresTest() {

    @Autowired
    protected lateinit var jdbcClient: JdbcClient

    protected val administrator: String by lazy { openAdministratorSession().accessToken }

    protected fun openAdministratorSession(): JsonNode {
        registerAdministrator()
        return signIn(ADMINISTRATOR_EMAIL).json(expectedStatus = 200)
    }

    protected fun accountId(accessToken: String): String = getAccount(accessToken).json(expectedStatus = 200)["id"].asString()

    protected fun operationsOn(targetId: String): List<JsonNode> =
        send(HttpMethod.GET, "/admin/operations", administrator).json(expectedStatus = 200)["operations"].values()
            .filter { targetId in setOf(it["accountId"].asString(""), it["storeId"].asString("")) }
}
