package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.ADMINISTRATOR_EMAIL
import io.github.velosobr.menulabs.ADMINISTRATOR_ID
import io.github.velosobr.menulabs.accounts.PASSWORD
import io.github.velosobr.menulabs.accounts.TestInbox
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.beans.factory.annotation.Autowired
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.io.path.writeText

private class ScriptResult(val exitCode: Int, val output: String)

class AdminScriptTest : AdminTest() {

    @TempDir
    private lateinit var folder: Path

    @Autowired
    private lateinit var inbox: TestInbox

    @BeforeEach
    fun createAdministrator() = registerAdministrator()

    @Test
    fun `whoami shows the ID that goes in the configuration`() {
        val id = accountId(openSession().accessToken)

        assertSucceeded(id, run("whoami", email, PASSWORD))
    }

    @Test
    fun `the administrator sends a link, sees the operation and leaves no session`() {
        val id = accountId(openSession().accessToken)
        val before = countSessionsOfTheAdministrator()

        assertSucceeded("Done", run("recovery-link", ADMINISTRATOR_EMAIL, PASSWORD, email))

        inbox.awaitEmails(email)
        assertSucceeded("RECOVERY_LINK\taccount $id", run("operations", ADMINISTRATOR_EMAIL, PASSWORD))
        assertEquals(before, countSessionsOfTheAdministrator())
    }

    @Test
    fun `the administrator blocks a store by its address, and lets it work again`() {
        val store = createStore(openSession().accessToken).json(expectedStatus = 201)["id"].asString()

        assertSucceeded("$slug is blocked", run("block https://menulabs.example/$slug/ FRAUD", ADMINISTRATOR_EMAIL, PASSWORD))
        assertSucceeded("\"blocked\": true", run("store $slug", ADMINISTRATOR_EMAIL, PASSWORD))
        assertRefused("409 STORE_ALREADY_BLOCKED", run("block $slug FRAUD", ADMINISTRATOR_EMAIL, PASSWORD))
        assertSucceeded("BLOCK_STORE\tstore $store\tFRAUD", run("operations", ADMINISTRATOR_EMAIL, PASSWORD))
        assertSucceeded("$slug works again", run("unblock $slug", ADMINISTRATOR_EMAIL, PASSWORD))
        assertSucceeded("\"blocked\": false", run("store $slug", ADMINISTRATOR_EMAIL, PASSWORD))
    }

    @Test
    fun `the new e-mail of a person is typed twice`() {
        openSession()

        assertRefused("different", run("change-email", ADMINISTRATOR_EMAIL, PASSWORD, email, "new-$email", "nwe-$email"))
        assertRefused("404 NOT_FOUND", run("cancel-email-change", ADMINISTRATOR_EMAIL, PASSWORD, email))
        assertSucceeded("after 3 days", run("change-email", ADMINISTRATOR_EMAIL, PASSWORD, email, "new-$email", "new-$email"))
        assertRefused("409 EMAIL_CHANGE_TOO_EARLY", run("finish-email-change", ADMINISTRATOR_EMAIL, PASSWORD, email))
        assertSucceeded("stays the same", run("cancel-email-change", ADMINISTRATOR_EMAIL, PASSWORD, email))
    }

    @Test
    fun `a common account is refused`() {
        openSession()

        assertRefused("403 FORBIDDEN", run("operations", email, PASSWORD))
        assertRefused("403 FORBIDDEN", run("recovery-link", email, PASSWORD, email))
        assertRefused("403 FORBIDDEN", run("block $slug FRAUD", email, PASSWORD))
    }

    @Test
    fun `a password with every kind of character works, and a wrong one is refused`() {
        val password = """aspas " barra \ cifrão ${'$'}HOME açaí 'x' \n"""
        register(password = password.replace("\\", "\\\\").replace("\"", "\\\"")).expectStatus().isCreated

        assertSucceeded("\"id\"", run("whoami", email, password))
        assertRefused("422 INVALID_CREDENTIALS", run("whoami", email, "$password wrong"))
    }

    @Test
    fun `a password never goes in clear text to another computer`() {
        assertRefused("https", run("whoami", email, PASSWORD, backend = "http://menulabs.example"))
    }

    @Test
    fun `an unknown command asks for nothing and explains the others`() {
        assertRefused("recovery-link", run("unknown"))
    }

    private fun assertSucceeded(expected: String, result: ScriptResult) {
        assertTrue(result.exitCode == 0 && expected in result.output) { "${result.exitCode}: ${result.output}" }
        assertNoSecrets(result)
    }

    private fun assertRefused(expected: String, result: ScriptResult) {
        assertTrue(result.exitCode != 0 && expected in result.output) { "${result.exitCode}: ${result.output}" }
        assertNoSecrets(result)
    }

    private fun assertNoSecrets(result: ScriptResult) {
        assertEquals(emptyList<String>(), listOf(PASSWORD, "eyJ", "mlr_", "mlp_").filter { it in result.output })
    }

    private fun countSessionsOfTheAdministrator(): Int =
        jdbcClient.sql("SELECT count(*) FROM accounts.sessions WHERE user_id = ?").param(ADMINISTRATOR_ID).query(Int::class.java).single()

    private fun run(command: String, vararg answers: String, backend: String = baseUrl): ScriptResult {
        val input = folder.resolve("answers").also { file -> file.writeText(answers.joinToString("") { "$it\n" }) }
        val process = ProcessBuilder(listOf("sh", System.getProperty("menulabs.admin.script")) + command.split(" "))
            .redirectInput(input.toFile())
            .redirectErrorStream(true)
            .apply { environment()["MENULABS_BACKEND_URL"] = backend }
            .start()
        val output = process.inputStream.bufferedReader().readText()
        assertTrue(process.waitFor(30, TimeUnit.SECONDS)) { output }
        return ScriptResult(process.exitValue(), output)
    }
}
