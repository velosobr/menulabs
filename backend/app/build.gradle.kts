plugins {
    id("menulabs.spring.application")
}

dependencies {
    implementation(project(":backend:accounts"))
    implementation(project(":backend:common"))
    implementation(project(":backend:orders"))
    implementation(libs.flyway.database.postgresql)
    implementation(libs.micrometer.tracing.bridge.otel)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.opentelemetry)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.springdoc.openapi)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.archunit)
    testImplementation(libs.opentelemetry.sdk.testing)
    testImplementation(libs.spring.boot.starter.opentelemetry.test)
    testImplementation(libs.spring.boot.starter.security.oauth2.resource.server)
    testImplementation(libs.spring.boot.starter.validation)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
}

tasks.test {
    val composeFile = rootProject.layout.projectDirectory.file("compose.yaml")
    val postgresImage = providers.fileContents(composeFile).asText.map { compose ->
        requireNotNull(Regex("""image: (postgres:\S+)""").find(compose)) { "compose.yaml has no postgres image" }.groupValues[1]
    }
    systemProperty("menulabs.postgres.image", postgresImage.get())
    val databaseRoles = rootProject.layout.projectDirectory.file("backend/database/roles.sql")
    inputs.file(databaseRoles).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.database.roles", databaseRoles.asFile.path)
}
