package io.github.velosobr.menulabs.buildlogic

internal object ModuleBoundaries {

    private val allowedAreas = mapOf(
        "backend" to setOf("backend", "shared", "api-contract"),
        "bff" to setOf("bff", "shared", "api-contract"),
        "app" to setOf("app", "shared", "api-contract"),
        "shared" to setOf("shared"),
        "api-contract" to setOf("api-contract"),
    )

    private const val BACKEND_APPLICATION = ":backend:app"
    private const val BACKEND_COMMON = ":backend:common"

    fun violations(module: String, dependencies: Set<String>): List<String> {
        val area = areaOf(module)
        val allowed = allowedAreas[area]
            ?: return listOf(
                "$module is outside the known areas: ${allowedAreas.keys.sorted().joinToString()}. " +
                    "Define its boundaries in ModuleBoundaries.kt.",
            )

        val (insideAllowedAreas, outsideAllowedAreas) = dependencies.sorted().partition { areaOf(it) in allowed }

        return outsideAllowedAreas
            .map { "$module must not depend on $it. Allowed areas for $area: ${allowed.sorted().joinToString()}." } +
            backendViolations(module, insideAllowedAreas)
    }

    private fun backendViolations(module: String, dependencies: List<String>): List<String> {
        if (areaOf(module) != "backend" || module == BACKEND_APPLICATION) return emptyList()
        val allowed = setOf(BACKEND_COMMON) - module

        return dependencies
            .filter { areaOf(it) == "backend" && it != module && it !in allowed }
            .map { "$module must not depend on $it. Allowed backend modules: ${allowed.joinToString().ifEmpty { "none" }}." }
    }

    private fun areaOf(module: String): String = module.removePrefix(":").substringBefore(':')
}
