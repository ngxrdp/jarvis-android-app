plugins {
    id("com.android.application")
}

android {
    namespace = "com.jarvis.dost"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.jarvis.dost"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
