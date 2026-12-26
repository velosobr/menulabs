plugins {
    base
}

tasks.check {
    dependsOn(gradle.includedBuild("build-logic").task(":boundaries:check"))
    dependsOn(gradle.includedBuild("build-logic").task(":convention:check"))
}
