plugins {
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

val fixedToolVersions = mapOf(
    "com.google.guava:guava" to "33.7.2-jre",
    "org.bouncycastle:bcpkix-jdk18on" to "1.85",
    "org.bouncycastle:bcprov-jdk18on" to "1.85",
    "org.bouncycastle:bcutil-jdk18on" to "1.85",
)
val fixedNettyVersion = "4.1.137.Final"

subprojects {
    // The Android plugin 9.3.3 brings vulnerable versions to these tools.
    configurations.matching { it.name == "androidLintTool" || it.name.startsWith("unified-test-platform") }.configureEach {
        resolutionStrategy.eachDependency {
            val fixedVersion = fixedToolVersions["${requested.group}:${requested.name}"]
                ?: fixedNettyVersion.takeIf { requested.group == "io.netty" && requested.version.orEmpty().startsWith("4.1.") }
            fixedVersion?.let { useVersion(it) }
        }
    }
}
