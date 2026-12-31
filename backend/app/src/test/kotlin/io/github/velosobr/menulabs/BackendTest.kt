package io.github.velosobr.menulabs

import org.junit.jupiter.api.BeforeEach
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.jdbc.datasource.SingleConnectionDataSource
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.MountableFile
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

val SIGNING_KEY: String = "${UUID.randomUUID()}"

val IMAGE_FOLDER: Path = Files.createTempDirectory("menulabs-images").also { it.toFile().deleteOnExit() }

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class)
abstract class BackendTest {

    @LocalServerPort
    private var port = 0

    protected val baseUrl: String get() = "http://localhost:$port"

    protected lateinit var client: RestTestClient

    @BeforeEach
    fun setUpClient() {
        client = RestTestClient.bindToServer().baseUrl(baseUrl).build()
    }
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
        properties.add("menulabs.media.directory", IMAGE_FOLDER::toString)
        properties.add("menulabs.storefront.public-url") { "https://menulabs.example/" }
    }
}

fun PostgreSQLContainer.ownerDataSource() = SingleConnectionDataSource(jdbcUrl, "menulabs_owner", "owner", true)

fun PostgreSQLContainer.administratorDataSource() = SingleConnectionDataSource(jdbcUrl, username, password, true)
