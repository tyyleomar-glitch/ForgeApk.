plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.gameopt.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gameopt.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "5.3"
    }
}
