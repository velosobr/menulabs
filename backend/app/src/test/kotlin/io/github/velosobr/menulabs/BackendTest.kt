package io.github.velosobr.menulabs

import io.github.velosobr.menulabs.accounts.Account
import io.github.velosobr.menulabs.accounts.AccountRepository
import io.github.velosobr.menulabs.accounts.DASHBOARD_URL
import io.github.velosobr.menulabs.accounts.EmailTestConfiguration
import io.github.velosobr.menulabs.accounts.PASSWORD
import io.github.velosobr.menulabs.accounts.PasswordHasher
import io.github.velosobr.menulabs.accounts.StoreMemberRepository
import io.github.velosobr.menulabs.accounts.UserId
import io.github.velosobr.menulabs.common.store.StoreId
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.jdbc.datasource.SingleConnectionDataSource
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.MountableFile
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

val SIGNING_KEY: String = "${UUID.randomUUID()}"

val ADMINISTRATOR_ID: UUID = UUID.fromString("a0a5a270-0000-4000-8000-000000000001")

const val ADMINISTRATOR_EMAIL = "administrator@example.com"

val IMAGE_FOLDER: Path = Files.createTempDirectory("menulabs-images").also { it.toFile().deleteOnExit() }

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class, EmailTestConfiguration::class)
abstract class BackendTest {

    @LocalServerPort
    private var port = 0

    @Autowired
    private lateinit var storeMemberRepository: StoreMemberRepository

    @Autowired
    private lateinit var accountRepository: AccountRepository

    @Autowired
    private lateinit var passwordHasher: PasswordHasher

    protected val baseUrl: String get() = "http://localhost:$port"

    protected lateinit var client: RestTestClient

    @BeforeEach
    fun setUpClient() {
        client = RestTestClient.bindToServer().baseUrl(baseUrl).build()
    }

    /** Creates an account that owns the stores, and returns its access token. */
    protected fun signInAsOwnerOf(vararg stores: UUID): String {
        val accessToken = answerOf(
            client.post().uri("/auth/registrations").contentType(MediaType.APPLICATION_JSON)
                .body("""{"name":"Marina Teste","email":"${UUID.randomUUID()}@example.com","password":"$PASSWORD"}"""),
        )["accessToken"].asString()
        stores.forEach { storeMemberRepository.insertOwner(UserId(accountIdOf(accessToken)), StoreId(it)) }
        return accessToken
    }

    protected fun accountIdOf(accessToken: String): UUID =
        UUID.fromString(answerOf(client.get().uri("/account").headers { it.setBearerAuth(accessToken) })["id"].asString())

    protected fun registerAdministrator() {
        val account = Account(UserId(ADMINISTRATOR_ID), "Administrator", ADMINISTRATOR_EMAIL)
        accountRepository.insertAccount(account, passwordHasher.hashPassword(PASSWORD), Instant.now())
    }

    private fun answerOf(request: RestTestClient.RequestHeadersSpec<*>): JsonNode =
        JsonMapper.shared().readTree(request.exchange().expectStatus().is2xxSuccessful.expectBody(String::class.java).returnResult().responseBody)
}

@TestConfiguration(proxyBeanMethods = false)
class PostgresTestConfiguration {

    @Bean
    fun postgres(): PostgreSQLContainer = PostgreSQLContainer(System.getProperty("menulabs.postgres.image"))
        .withEnv(mapOf("MENULABS_OWNER_PASSWORD" to "owner", "MENULABS_APP_PASSWORD" to "app"))
        .withCopyFileToContainer(
            MountableFile.forHostPath(System.getProperty("menulabs.database.roles")),
            "/docker-entrypoint-initdb.d/roles.sql",
        )

    @Bean
    fun databaseProperties(postgres: PostgreSQLContainer) = DynamicPropertyRegistrar { properties ->
        properties.add("spring.datasource.url", postgres::getJdbcUrl)
        properties.add("spring.datasource.username") { "menulabs_app" }
        properties.add("spring.datasource.password") { "app" }
        properties.add("spring.flyway.user") { "menulabs_owner" }
        properties.add("spring.flyway.password") { "owner" }
        properties.add("menulabs.auth.signing-key", SIGNING_KEY::toString)
        properties.add("menulabs.admin.account-ids") { "$ADMINISTRATOR_ID" }
        properties.add("menulabs.media.directory", IMAGE_FOLDER::toString)
        properties.add("menulabs.storefront.public-url") { "https://menulabs.example/" }
        properties.add("menulabs.dashboard.public-url") { "$DASHBOARD_URL/" }
        properties.add("menulabs.email.from") { "MenuLabs <nao-responda@menulabs.example>" }
        properties.add("menulabs.email.retry-delay") { "10ms" }
        properties.add("spring.mail.host") { "smtp.menulabs.example" }
    }
}

fun PostgreSQLContainer.ownerDataSource() = SingleConnectionDataSource(jdbcUrl, "menulabs_owner", "owner", true)

fun PostgreSQLContainer.administratorDataSource() = SingleConnectionDataSource(jdbcUrl, username, password, true)
