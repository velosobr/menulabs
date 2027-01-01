package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpMethod
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

class AdminAccessTest : AdminTest() {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    @TestFactory
    fun `attack on`(): List<DynamicTest> {
        val routes = handlerMapping.handlerMethods.keys
            .flatMap { mapping -> mapping.methodsCondition.methods.flatMap { method -> mapping.patternValues.map { method.asHttpMethod() to it } } }
            .filter { (_, path) -> path.startsWith("/admin") }
        assertTrue(routes.size >= 2) { "$routes" }
        val owner = openAccount().also { createStore(it).expectStatus().isCreated }
        val oldSession = administratorSessionWithOldPassword()

        return routes.flatMap { (method, pattern) ->
            val path = pattern.replace("{slug}", slug)
            listOf(
                dynamicTest("$method $pattern without a session") { assertEquals("UNAUTHORIZED", send(method, path, accessToken = null).code(expectedStatus = 401)) },
                dynamicTest("$method $pattern with a common account") { assertEquals("FORBIDDEN", send(method, path, owner).code(expectedStatus = 403)) },
                dynamicTest("$method $pattern with an old password") {
                    assertEquals("REAUTHENTICATION_REQUIRED", send(method, path, oldSession).code(expectedStatus = 403))
                },
            )
        }
    }

    @Test
    fun `an administrator does not enter the stores of others`() {
        val storeId = createStore(openAccount()).json(expectedStatus = 201)["id"].asString()

        assertEquals("NOT_FOUND", getStore(storeId, administrator).code(expectedStatus = 404))
    }

    private fun administratorSessionWithOldPassword(): String {
        val session = openAdministratorSession()
        jdbcClient.sql("UPDATE accounts.sessions SET authenticated_at = now() - interval '6 minutes' WHERE user_id = ?").param(ADMINISTRATOR_ID).update()
        return post("/auth/refresh", """{"refreshToken":"${session.refreshToken}"}""").json(expectedStatus = 200).accessToken
    }
}
