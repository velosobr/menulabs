plugins {
    id("menulabs.spring.module")
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)

    testImplementation(libs.spring.boot.starter.validation)
    testImplementation(libs.spring.boot.starter.webmvc.test)
}
