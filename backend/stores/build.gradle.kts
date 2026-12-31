plugins {
    id("menulabs.spring.module")
}

dependencies {
    implementation(project(":backend:common"))
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.jdbc)
}

tasks.test {
    val examples = rootProject.layout.projectDirectory.dir("domain-examples")
    inputs.dir(examples).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("menulabs.domain-examples", examples.asFile.path)
}
