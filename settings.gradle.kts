pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("menulabs.module-boundaries")
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "menulabs"

include(":backend:accounts")
include(":backend:admin")
include(":backend:app")
include(":backend:catalog")
include(":backend:common")
include(":backend:media")
include(":backend:orders")
include(":backend:stores")
include(":bff")
include(":shared")

val hasAndroidSdk = !providers.environmentVariable("ANDROID_HOME").orNull.isNullOrBlank() || file("local.properties").exists()
if (hasAndroidSdk) {
    include(":app:android")
    include(":app:catalog")
    include(":app:dashboard")
} else {
    logger.lifecycle("Android SDK not found. This build does not include the app.")
}
