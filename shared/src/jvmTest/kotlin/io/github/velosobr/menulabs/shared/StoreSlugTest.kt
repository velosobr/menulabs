package io.github.velosobr.menulabs.shared

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class StoreSlugTest {

    @ParameterizedTest
    @ValueSource(strings = ["images", "api", "assets", "login", "menulabs", "menulabs-suporte", "menulabsoficial"])
    fun `the words of the platform are reserved`(slug: String) {
        assertTrue(isReservedStoreSlug(slug))
    }

    @ParameterizedTest
    @ValueSource(strings = ["brasa-27", "loja-da-ana", "imagens", "api-doce", "o-menulabs"])
    fun `a word is reserved only by itself`(slug: String) {
        assertFalse(isReservedStoreSlug(slug))
    }
}
