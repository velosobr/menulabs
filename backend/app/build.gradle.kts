plugins {
    id("menulabs.spring.application")
}

dependencies {
    implementation(project(":backend:accounts"))
    implementation(project(":backend:admin"))
    implementation(project(":backend:catalog"))
    implementation(project(":backend:common"))
    implementation(project(":backend:media"))
    implementation(project(":backend:orders"))
    implementation(project(":backend:stores"))
    implementation(libs.flyway.database.postgresql)
    implementation(libs.micrometer.tracing.bridge.otel)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.opentelemetry)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.springdoc.openapi)
    runtimeOnly(libs.postgresql)

    testImplementation(testFixtures(project(":backend:media")))
    testImplementation(libs.archunit)
    testImplementation(libs.opentelemetry.sdk.testing)
    testImplementation(libs.spring.boot.starter.mail)
    testImplementation(libs.spring.boot.starter.opentelemetry.test)
    testImplementation(libs.spring.boot.starter.security.oauth2.resource.server)
    testImplementation(libs.spring.boot.starter.validation)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
}

tasks.bootJar {
    // The encoder of the images is native.
    manifest { attributes("Enable-Native-Access" to "ALL-UNNAMED") }
}

tasks.test {
    val composeFile = rootProject.layout.projectDirectory.file("compose.yaml")
    fun imageOf(name: String) = providers.fileContents(composeFile).asText.map { compose ->
        requireNotNull(Regex("""image: ($name:\S+)""").find(compose)) { "compose.yaml has no $name image" }.groupValues[1]
    }
    systemProperty("menulabs.postgres.image", imageOf("postgres").get())
    systemProperty("menulabs.mailbox.image", imageOf("axllent/mailpit").get())
    val databaseRoles = rootProject.layout.projectDirectory.file("backend/database/roles.sql")
    inputs.file(databaseRoles).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.database.roles", databaseRoles.asFile.path)
    val adminScript = rootProject.layout.projectDirectory.file("backend/scripts/admin.sh")
    inputs.file(adminScript).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.admin.script", adminScript.asFile.path)
}
