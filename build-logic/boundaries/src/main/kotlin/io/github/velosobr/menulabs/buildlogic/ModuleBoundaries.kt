package io.github.velosobr.menulabs.buildlogic

internal object ModuleBoundaries {

    private val allowedAreas = mapOf(
        "backend" to setOf("backend", "shared", "api-contract"),
        "bff" to setOf("bff", "shared", "api-contract"),
        "app" to setOf("app", "shared", "api-contract"),
        "shared" to setOf("shared"),
        "api-contract" to setOf("api-contract"),
    )

    fun violations(module: String, dependencies: Set<String>): List<String> {
        val area = areaOf(module)
        val allowed = allowedAreas[area]
            ?: return listOf(
                "$module is outside the known areas: ${allowedAreas.keys.sorted().joinToString()}. " +
                    "Define its boundaries in ModuleBoundaries.kt.",
            )

        return dependencies
            .filter { areaOf(it) !in allowed }
            .sorted()
            .map { "$module must not depend on $it. Allowed areas for $area: ${allowed.sorted().joinToString()}." }
    }

    private fun areaOf(module: String): String = module.removePrefix(":").substringBefore(':')
}
