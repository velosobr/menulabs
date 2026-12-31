plugins {
    id("menulabs.spring.module")
    `java-test-fixtures`
}

dependencies {
    implementation(project(":backend:common"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.jdbc)
    implementation(libs.twelvemonkeys.imageio.webp)
    implementation(libs.webp.imageio)

    testFixturesImplementation(libs.webp.imageio)
}
