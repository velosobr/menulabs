plugins {
    id("menulabs.spring.module")
}

dependencies {
    implementation(project(":backend:common"))
    implementation(libs.spring.boot.starter.mail)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.jdbc)
    // Spring Security needs it for Argon2.
    runtimeOnly(libs.bouncycastle.provider)
}
