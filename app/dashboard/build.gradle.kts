import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("menulabs.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    explicitApi = ExplicitApiMode.Disabled

    android {
        namespace = "io.github.velosobr.menulabs.app"
        compileSdk = 37
        minSdk = 26
        androidResources.enable = true
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
        withDeviceTest {}
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("jvmAndAndroid") {
                withJvm()
                withCompilations { it.target.name == "android" }
            }
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(rootProject.file("design"))
        }
        commonMain.dependencies {
            implementation(libs.compose.components.resources)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
            implementation(libs.navigationevent.compose)
        }
        named("jvmAndAndroidMain") {
            dependencies {
                implementation(libs.ktor.client.okhttp)
            }
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.jna)
            implementation(libs.jna.platform)
            implementation(libs.kotlinx.coroutines.swing)
        }
        named("androidDeviceTest") {
            dependencies {
                implementation(libs.androidx.test.runner)
            }
        }
        jvmTest.dependencies {
            implementation(libs.archunit)
            implementation(libs.compose.ui.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}

compose.desktop.application {
    mainClass = "io.github.velosobr.menulabs.app.MainKt"
    jvmArgs("-Dmenulabs.version=0.1.0")
    listOf("menulabs.api-url", "menulabs.dashboard-url", "menulabs.order-actions").forEach { jvmArgs("-D$it=${providers.gradleProperty(it).get()}") }
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

val localEnvironmentTag = "local-environment"
val protectedStorageTag = "protected-storage"

tasks.withType<Test>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.named<Test>("jvmTest") {
    useJUnitPlatform { excludeTags(localEnvironmentTag, protectedStorageTag) }
    val contract = rootProject.layout.projectDirectory.dir("api-contract")
    inputs.files(contract.dir("examples"), contract.file("openapi.yaml")).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(rootProject.layout.projectDirectory.dir("domain-examples")).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("menulabs.api-contract", contract.asFile.path)
}

tasks.register<Test>("localEnvironmentTest") {
    description = "Follows orders from the storefront to the app, in the running local environment."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    val tests = kotlin.jvm().compilations.getByName("test")
    testClassesDirs = tests.output.classesDirs
    classpath = tests.output.allOutputs + tests.runtimeDependencyFiles
    useJUnitPlatform { includeTags(localEnvironmentTag) }
    systemProperty("menulabs.storefront", rootProject.layout.projectDirectory.dir("storefront").asFile.path)
    systemProperty("menulabs.report", layout.buildDirectory.file("order-journey.md").get().asFile.path)
    outputs.upToDateWhen { false }
}

tasks.register<Test>("protectedStorageTest") {
    description = "Stores a secret in the protected storage of this computer."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    val tests = kotlin.jvm().compilations.getByName("test")
    testClassesDirs = tests.output.classesDirs
    classpath = tests.output.allOutputs + tests.runtimeDependencyFiles
    useJUnitPlatform { includeTags(protectedStorageTag) }
    testLogging.showStandardStreams = true
    outputs.upToDateWhen { false }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "io.github.velosobr.menulabs.app.resources"
}
