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
            buildConfigField("String", "DASHBOARD_URL", "\"${providers.gradleProperty("menulabs.dashboard-url").get()}\"")
            buildConfigField("boolean", "HAS_ORDER_ACTIONS", providers.gradleProperty("menulabs.order-actions").get())
        }
        release {
            // TODO(deploy): use the public addresses of the BFF and of the web dashboard.
            buildConfigField("String", "API_URL", "\"https://menulabs.invalid/api\"")
            buildConfigField("String", "DASHBOARD_URL", "\"https://menulabs.invalid\"")
            buildConfigField("boolean", "HAS_ORDER_ACTIONS", "false")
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
