plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.tokyo.panel"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tokyo.panel"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "2.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
