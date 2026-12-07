plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "bylaev.nonce.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "bylaev.nonce.keyboard"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0-prototype"
    }
}

dependencies {
    implementation(project(":core"))
}
