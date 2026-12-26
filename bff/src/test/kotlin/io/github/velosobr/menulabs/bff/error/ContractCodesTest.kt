package io.github.velosobr.menulabs.bff.error

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.yaml.snakeyaml.Yaml
import java.io.File

class ContractCodesTest {

    private val schemas = File(System.getProperty("menulabs.api-contract")).reader()
        .use { Yaml().load<Map<String, Any>>(it) }
        .child("components")
        .child("schemas")

    @Test
    fun `problem codes are the ones of the contract`() {
        assertEquals(schemas.child("ProblemCode")["enum"], ProblemCode.entries.map { it.name })
    }

    @Test
    fun `error codes are the ones of the contract`() {
        assertEquals(schemas.child("ErrorCode")["enum"], ErrorCode.entries.map { it.name })
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any>.child(name: String) = getValue(name) as Map<String, Any>
}
