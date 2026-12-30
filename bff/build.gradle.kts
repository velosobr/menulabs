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

val localEnvironmentTag = "local-environment"

tasks.withType<Test>().configureEach {
    val contract = rootProject.layout.projectDirectory.dir("api-contract")
    val streamExample = "examples/order-changes-stream.json"
    inputs.files(contract.file("openapi.yaml"), contract.file(streamExample)).withPathSensitivity(PathSensitivity.NAME_ONLY)
    systemProperty("menulabs.api-contract", contract.file("openapi.yaml").asFile.path)
    systemProperty("menulabs.api-contract.stream-example", contract.file(streamExample).asFile.path)
}

tasks.test {
    useJUnitPlatform { excludeTags(localEnvironmentTag) }
}

tasks.register<Test>("localEnvironmentTest") {
    description = "Checks the BFF of the running local environment."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags(localEnvironmentTag) }
    outputs.upToDateWhen { false }
    testLogging.showStandardStreams = true
}
