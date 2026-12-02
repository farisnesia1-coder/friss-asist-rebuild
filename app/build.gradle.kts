plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.friss.assist"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.friss.assist"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "Rebuild-0.2"
    }

    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("com.google.mlkit:text-recognition:16.0.1")
}
