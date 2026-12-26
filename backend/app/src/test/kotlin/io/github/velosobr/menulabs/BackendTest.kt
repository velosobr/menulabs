package io.github.velosobr.menulabs

import org.junit.jupiter.api.BeforeEach
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.postgresql.PostgreSQLContainer

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class)
abstract class BackendTest {

    @LocalServerPort
    private var port = 0

    protected lateinit var client: RestTestClient

    @BeforeEach
    fun setUpClient() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }
}

@TestConfiguration(proxyBeanMethods = false)
class PostgresTestConfiguration {

    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer(System.getProperty("menulabs.postgres.image"))
}
