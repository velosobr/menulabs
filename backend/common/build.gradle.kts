plugins {
    id("menulabs.spring.module")
}

dependencies {
    api(project(":shared"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.jdbc)

    testImplementation(libs.spring.boot.starter.validation)
    testImplementation(libs.spring.boot.starter.webmvc.test)
}
