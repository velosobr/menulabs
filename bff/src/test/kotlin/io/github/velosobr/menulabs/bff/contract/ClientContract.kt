package io.github.velosobr.menulabs.bff.contract

import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SpecificationVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.io.File

object ClientContract {

    private val jsonMapper = JsonMapper()
    private val registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
    private val components = File(System.getProperty("menulabs.api-contract")).reader()
        .use { Yaml(SafeConstructor(LoaderOptions())).load<Map<String, Any>>(it) }
        .getValue("components")
        .let(::withoutUnknownFields)

    fun assertFollows(schemaName: String, json: String) {
        assertEquals(emptyList<String>(), problemsOf(schemaName, json)) { "Not a $schemaName: $json" }
    }

    fun problemsOf(schemaName: String, json: String): List<String> {
        val document = mapOf("\$ref" to "#/components/schemas/$schemaName", "components" to components)
        return registry.getSchema(jsonMapper.valueToTree(document))
            .validate(jsonMapper.readTree(json)) { context -> context.executionConfig { it.formatAssertionsEnabled(true) } }
            .map { it.toString() }
    }

    fun exampleOf(name: String): JsonNode =
        jsonMapper.readTree(File(System.getProperty("menulabs.api-contract")).resolveSibling("examples/$name.json"))["value"]

    private fun withoutUnknownFields(node: Any?): Any? = when (node) {
        is Map<*, *> -> node.mapValues { withoutUnknownFields(it.value) } +
            if (node["properties"] is Map<*, *> && "additionalProperties" !in node) mapOf("additionalProperties" to false) else emptyMap()
        is List<*> -> node.map(::withoutUnknownFields)
        else -> node
    }
}
