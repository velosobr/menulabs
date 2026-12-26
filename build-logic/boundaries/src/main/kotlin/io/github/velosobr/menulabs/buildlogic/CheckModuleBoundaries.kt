package io.github.velosobr.menulabs.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "The check is faster than a cache lookup")
abstract class CheckModuleBoundaries : DefaultTask() {

    @get:Input
    abstract val module: Property<String>

    @get:Input
    abstract val moduleDependencies: SetProperty<String>

    @TaskAction
    fun check() {
        val violations = ModuleBoundaries.violations(module.get(), moduleDependencies.get())
        if (violations.isNotEmpty()) {
            throw GradleException(violations.joinToString("\n"))
        }
    }
}
