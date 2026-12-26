plugins {
    id("menulabs.kotlin.multiplatform")
}

kotlin {
    sourceSets {
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.spring.boot.bom))
            implementation(libs.jackson.module.kotlin)
        }
    }
}

tasks.named<Test>("jvmTest") {
    val examples = rootProject.layout.projectDirectory.dir("domain-examples")
    inputs.dir(examples).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("menulabs.domain-examples", examples.asFile.path)
}
