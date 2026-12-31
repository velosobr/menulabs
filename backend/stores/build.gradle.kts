plugins {
    id("menulabs.spring.module")
}

dependencies {
    implementation(project(":backend:common"))
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.jdbc)
}
