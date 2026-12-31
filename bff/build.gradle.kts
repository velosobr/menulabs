import org.springframework.boot.gradle.tasks.run.BootRun

plugins {
    id("menulabs.spring.application")
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.kotlinx.html)
    implementation(libs.micrometer.tracing.bridge.otel)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.opentelemetry)
    implementation(libs.spring.boot.starter.restclient)
    implementation(libs.spring.boot.starter.webmvc)

    testImplementation(libs.archunit)
    testImplementation(libs.json.schema.validator)
    testImplementation(libs.jsoup)
    testImplementation(libs.opentelemetry.sdk.testing)
    testImplementation(libs.spring.boot.starter.opentelemetry.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
}

val storefront = rootProject.layout.projectDirectory.dir("storefront")
val storefrontIsPrebuilt = providers.gradleProperty("menulabs.storefront.prebuilt").map(String::toBoolean).orElse(false)

val installStorefront = tasks.register<Exec>("installStorefront") {
    description = "Downloads the tools that build the styles and scripts of the storefront."
    enabled = !storefrontIsPrebuilt.get()
    workingDir(storefront)
    commandLine("npm", "ci", "--no-audit", "--no-fund")
    inputs.files(storefront.file("package.json"), storefront.file("package-lock.json"))
    outputs.file(storefront.file("node_modules/.package-lock.json"))
}

val buildStorefront = tasks.register<Exec>("buildStorefront") {
    description = "Builds the styles and scripts of the storefront."
    enabled = !storefrontIsPrebuilt.get()
    dependsOn(installStorefront)
    workingDir(storefront)
    commandLine("npm", "run", "build")
    inputs.files(storefront.dir("src"), storefront.dir("icons"), storefront.files("build.mjs", "package-lock.json"))
    inputs.files(rootProject.fileTree("design") { include("*.css", "fonts/*.woff2") })
    inputs.files(rootProject.fileTree("rules-ts") { include("*.ts") })
    outputs.dir(storefront.dir("dist"))
}

tasks.processResources {
    dependsOn(buildStorefront)
    into("storefront") {
        from(storefront.dir("dist"))
        from(rootProject.layout.projectDirectory.file("design/menulabs.tokens.json"))
    }
}

tasks.withType<BootRun>().matching { it.name == "bootTestRun" }.configureEach {
    systemProperty("menulabs.api-contract", rootProject.file("api-contract/openapi.yaml").path)
}

val localEnvironmentTag = "local-environment"

tasks.withType<Test>().configureEach {
    systemProperty("jdk.httpclient.allowRestrictedHeaders", "host")
    val contract = rootProject.layout.projectDirectory.dir("api-contract")
    val streamExample = "examples/order-changes-stream.json"
    inputs.files(contract.file("openapi.yaml"), contract.file(streamExample), contract.dir("examples").asFileTree).withPathSensitivity(PathSensitivity.NAME_ONLY)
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
