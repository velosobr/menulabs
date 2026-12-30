plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.velosobr.menulabs"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.velosobr.menulabs"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_URL", "\"http://localhost:8081/api\"")
            // TODO(app-auth): use the store of the session.
            buildConfigField("String", "STORE_ID", "\"${providers.gradleProperty("menulabs.store-id").get()}\"")
        }
        release {
            // TODO(deploy): use the public address of the BFF.
            buildConfigField("String", "API_URL", "\"https://menulabs.invalid/api\"")
            buildConfigField("String", "STORE_ID", "\"\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":app:dashboard"))
    implementation(libs.androidx.activity.compose)
    debugImplementation(project(":app:catalog"))
}
