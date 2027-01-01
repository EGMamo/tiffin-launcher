import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Release signing. TIFFIN_SIGNING names a properties file, kept outside this project, with
// storeFile (relative to that file), storePassword, keyAlias and keyPassword.
// Without it, a release build is signed with your own debug key.
val signing = System.getenv("TIFFIN_SIGNING")?.let { File(it) }?.takeIf { it.exists() }
val keys = Properties().apply { signing?.inputStream()?.use { load(it) } }

android {
    namespace = "app.tiffin.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.tiffin.launcher"
        minSdk = 34
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    signingConfigs {
        if (signing != null) create("release") {
            storeFile = File(signing.parentFile, keys.getProperty("storeFile"))
            storePassword = keys.getProperty("storePassword")
            keyAlias = keys.getProperty("keyAlias")
            keyPassword = keys.getProperty("keyPassword")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
        // For installing from a file on the phone. Play Protect blocks apps with an accessibility
        // service there, so src/sideload/AndroidManifest.xml takes out double tap to sleep.
        create("sideload") { initWith(getByName("release")) }
    }
    // Google's encrypted list of libraries has no use outside the Play Store.
    dependenciesInfo { includeInApk = false; includeInBundle = false }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { aidl = true }
    lint { checkReleaseBuilds = false; abortOnError = false }
}

dependencies {
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.core:core-ktx:1.13.1")
}
