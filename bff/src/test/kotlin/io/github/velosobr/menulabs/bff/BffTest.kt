package io.github.velosobr.menulabs.bff

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.StoreAddress
import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.storefront.page.StoreMenus
import io.github.velosobr.menulabs.bff.storefront.page.StoreProducts
import io.github.velosobr.menulabs.bff.storefront.page.emptyMenu
import io.github.velosobr.menulabs.bff.storefront.page.sampleNow
import io.github.velosobr.menulabs.bff.storefront.page.sampleProducts
import io.github.velosobr.menulabs.bff.storefront.page.sampleStorefronts
import io.github.velosobr.menulabs.bff.storefront.page.storeWithPhotos
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Clock
import java.time.ZoneOffset
import kotlin.random.Random

const val DASHBOARD_URL = "https://painel.menulabs.example"

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["menulabs.dashboard.url=$DASHBOARD_URL", "menulabs.trusted-proxies=127.0.0.1,::1"])
@Import(StubBackendConfiguration::class, SampleStoresConfiguration::class)
abstract class BffTest {

    @LocalServerPort
    private var port = 0

    @Autowired
    protected lateinit var backend: StubBackend

    protected lateinit var client: RestTestClient

    protected val baseUrl: String get() = "http://localhost:$port"

    @BeforeEach
    fun prepare() {
        backend.reset()
        client = clientFrom(newNetwork())
    }

    /** The network is the last one of the header, as the proxy in front of the BFF writes it. */
    protected fun clientFrom(network: String): RestTestClient =
        RestTestClient.bindToServer().baseUrl(baseUrl).defaultHeader("X-Forwarded-For", network).build()

    protected fun newNetwork(): String = "2001:db8:%x:%x::1".format(Random.nextInt(0xffff), Random.nextInt(0xffff))
}

@TestConfiguration(proxyBeanMethods = false)
class StubBackendConfiguration {

    @Bean
    fun stubBackend() = StubBackend()

    @Bean
    fun backendUrl(backend: StubBackend) = DynamicPropertyRegistrar { it.add("menulabs.backend.url", backend::url) }
}

val sampleStore = storeWithPhotos.store
val otherSampleStore = sampleStore("b0a5a270-0000-4000-8000-000000000002", "Sushi do Porto", "sushi-do-porto")

private fun sampleStore(id: String, name: String, slug: String) = Store(
    id = id,
    profile = PublicStore(name, slug, "https://menulabs.example/$slug", currency = "BRL", timeZone = "America/Sao_Paulo"),
    address = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP"),
)

@TestConfiguration(proxyBeanMethods = false)
class SampleStoresConfiguration {

    @Bean
    @Primary
    fun sampleStores() = Stores(sampleStorefronts.map { it.store } + otherSampleStore)

    @Bean
    @Primary
    fun sampleMenus() = StoreMenus { store -> sampleStorefronts.find { it.store == store }?.menu ?: emptyMenu }

    @Bean
    @Primary
    fun sampleClock(): Clock = Clock.fixed(sampleNow, ZoneOffset.UTC)

    @Bean
    @Primary
    fun sampleStoreProducts(): StoreProducts = sampleProducts
}
