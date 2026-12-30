package io.github.velosobr.menulabs.bff.store

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext

private const val LOCAL_SLUG = "brasa-27"

class TemporaryStoresConfigTest {

    @Test
    fun `the local environment finds a store by its address and by its id`() {
        val stores = storesIn("local")
        val store = checkNotNull(stores.findBySlug(LOCAL_SLUG))

        assertEquals(store, stores.findById(store.id))
        assertNull(stores.findBySlug("unknown"))
    }

    @Test
    fun `outside the local environment there is no store`() {
        assertNull(storesIn("production").findBySlug(LOCAL_SLUG))
    }

    private fun storesIn(profile: String): Stores = AnnotationConfigApplicationContext().use { context ->
        context.environment.setActiveProfiles(profile)
        context.register(TemporaryStoresConfig::class.java)
        context.refresh()
        context.getBean(Stores::class.java)
    }
}
