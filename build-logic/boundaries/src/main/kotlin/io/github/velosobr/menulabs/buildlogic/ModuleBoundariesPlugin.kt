package io.github.velosobr.menulabs.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType

class ModuleBoundariesPlugin : Plugin<Settings> {

    override fun apply(settings: Settings) {
        settings.gradle.lifecycle.beforeProject {
            if (path != ":") registerBoundaryCheck()
        }
    }
}

private fun Project.registerBoundaryCheck() {
    pluginManager.apply("lifecycle-base")

    val modulePath = path
    val declaredDependencies = provider {
        configurations
            .flatMap { it.dependencies.withType<ProjectDependency>() }
            .map { it.path }
            .toSet()
    }
    val checkModuleBoundaries = tasks.register<CheckModuleBoundaries>("checkModuleBoundaries") {
        group = "verification"
        description = "Checks that this module only depends on allowed areas."
        module.set(modulePath)
        moduleDependencies.set(declaredDependencies)
    }
    tasks.named("check") {
        dependsOn(checkModuleBoundaries)
    }
}
