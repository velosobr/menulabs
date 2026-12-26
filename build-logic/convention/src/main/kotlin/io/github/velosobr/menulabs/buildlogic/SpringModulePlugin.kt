package io.github.velosobr.menulabs.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class SpringModulePlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

        pluginManager.apply(KotlinJvmPlugin::class.java)
        pluginManager.apply("org.jetbrains.kotlin.plugin.spring")

        dependencies {
            "implementation"(platform(libs.findLibrary("spring-boot-bom").get()))
            "implementation"(libs.findLibrary("spring-boot-starter").get())
            "implementation"(libs.findLibrary("kotlin-reflect").get())
            "implementation"(libs.findLibrary("jackson-module-kotlin").get())
        }
    }
}
