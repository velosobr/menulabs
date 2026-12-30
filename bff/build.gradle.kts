plugins {
    id("menulabs.spring.application")
}

dependencies {
    implementation(libs.micrometer.tracing.bridge.otel)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.opentelemetry)
    implementation(libs.spring.boot.starter.restclient)
    implementation(libs.spring.boot.starter.webmvc)

    testImplementation(libs.archunit)
    testImplementation(libs.json.schema.validator)
    testImplementation(libs.opentelemetry.sdk.testing)
    testImplementation(libs.spring.boot.starter.opentelemetry.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
}

tasks.test {
    val contract = rootProject.layout.projectDirectory.file("api-contract/openapi.yaml")
    inputs.file(contract).withPathSensitivity(PathSensitivity.NONE)
    systemProperty("menulabs.api-contract", contract.asFile.path)
}
