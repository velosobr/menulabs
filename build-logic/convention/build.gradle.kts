plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.kotlin.allopen.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.spring.boot.gradlePlugin)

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
        register("kotlinMultiplatform") {
            id = "menulabs.kotlin.multiplatform"
            implementationClass = "io.github.velosobr.menulabs.buildlogic.KotlinMultiplatformPlugin"
        }
        register("springModule") {
            id = "menulabs.spring.module"
            implementationClass = "io.github.velosobr.menulabs.buildlogic.SpringModulePlugin"
        }
        register("springApplication") {
            id = "menulabs.spring.application"
            implementationClass = "io.github.velosobr.menulabs.buildlogic.SpringApplicationPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
    val catalog = rootDir.resolve("../gradle/libs.versions.toml")
    inputs.file(catalog).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.catalog", catalog.canonicalPath)
}
