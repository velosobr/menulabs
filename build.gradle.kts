buildscript {
    dependencies {
        // Fixed versions of vulnerable libraries that the Android plugin brings to the build.
        constraints {
            classpath("com.google.guava:guava:33.7.2-jre")
            classpath("org.bitbucket.b_c:jose4j:0.9.6")
            classpath("org.bouncycastle:bcpkix-jdk18on:1.85")
            classpath("org.bouncycastle:bcprov-jdk18on:1.85")
            classpath("org.jdom:jdom2:2.0.6.1")
        }
        if (findProject(":app") != null) classpath(libs.android.gradlePlugin)
    }
}

plugins {
    base
    // The Kotlin plugin fails when two modules load it in different class loaders.
    id("menulabs.kotlin.multiplatform") apply false
}

tasks.check {
    dependsOn(gradle.includedBuild("build-logic").task(":boundaries:check"))
    dependsOn(gradle.includedBuild("build-logic").task(":convention:check"))
}
