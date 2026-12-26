plugins {
    `kotlin-dsl`
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(gradleTestKit())
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    plugins {
        register("moduleBoundaries") {
            id = "menulabs.module-boundaries"
            implementationClass = "io.github.velosobr.menulabs.buildlogic.ModuleBoundariesPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
