package io.github.velosobr.menulabs.bff

import io.github.velosobr.menulabs.shared.isReservedStoreSlug
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.servlet.HandlerMapping
import org.springframework.web.servlet.handler.AbstractUrlHandlerMapping
import org.springframework.web.servlet.mvc.method.RequestMappingInfoHandlerMapping

class ReservedLinksTest : BffTest() {

    @Autowired
    private lateinit var handlerMappings: List<HandlerMapping>

    @Test
    fun `no store can take the address of a route`() {
        val paths = handlerMappings.flatMap { mapping ->
            when (mapping) {
                is RequestMappingInfoHandlerMapping -> mapping.handlerMethods.keys.flatMap { it.patternValues }
                is AbstractUrlHandlerMapping -> mapping.handlerMap.keys
                else -> emptyList()
            }
        }
        val firstWords = paths.map { it.removePrefix("/").substringBefore('/') }.filterNot { it.startsWith("{") }.toSet()

        assertTrue(firstWords.containsAll(setOf("actuator", "api", "assets", "error", "images"))) { "$firstWords" }
        assertEquals(emptyList<String>(), firstWords.filterNot(::isReservedStoreSlug))
    }
}
