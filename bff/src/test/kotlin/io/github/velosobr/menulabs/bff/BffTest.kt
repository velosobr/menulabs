package io.github.velosobr.menulabs.bff

import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.test.web.servlet.client.RestTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(StubBackendConfiguration::class)
abstract class BffTest {

    @LocalServerPort
    private var port = 0

    @Autowired
    protected lateinit var backend: StubBackend

    protected lateinit var client: RestTestClient

    @BeforeEach
    fun prepare() {
        backend.reset()
        client = RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }
}

@TestConfiguration(proxyBeanMethods = false)
class StubBackendConfiguration {

    @Bean
    fun stubBackend() = StubBackend()

    @Bean
    fun backendUrl(backend: StubBackend) = DynamicPropertyRegistrar { it.add("menulabs.backend.url", backend::url) }
}
