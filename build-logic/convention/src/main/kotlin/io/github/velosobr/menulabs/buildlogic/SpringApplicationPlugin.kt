package io.github.velosobr.menulabs.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named
import org.springframework.boot.gradle.tasks.run.BootRun

class SpringApplicationPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply(SpringModulePlugin::class.java)
        pluginManager.apply("org.springframework.boot")

        tasks.named<BootRun>("bootRun").configure {
            systemProperty("spring.profiles.active", "local")
        }
    }
}
