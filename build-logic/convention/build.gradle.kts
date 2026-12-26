plugins {
    `kotlin-dsl`
}

dependencies {
    implementation("org.apache.logging.log4j:log4j-core:2.14.1")
    implementation(libs.kotlin.gradlePlugin)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(gradleTestKit())
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    plugins {
        register("kotlinJvm") {
            id = "menulabs.kotlin.jvm"
            implementationClass = "io.github.velosobr.menulabs.buildlogic.KotlinJvmPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
    val catalog = rootDir.resolve("../gradle/libs.versions.toml")
    inputs.file(catalog).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.catalog", catalog.canonicalPath)
}
