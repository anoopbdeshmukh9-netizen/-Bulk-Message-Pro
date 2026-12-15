plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.bulkmessagepro"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.bulkmessagepro"
        minSdk = 26
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("org.apache.poi:poi-ooxml:5.3.0")
}
