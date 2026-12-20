plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val compileSdkVer = (System.getenv("COMPILE_SDK") ?: "36").toInt()
val composeBomVer = when {
    compileSdkVer >= 37 -> "2026.11.01"
    compileSdkVer >= 36 -> "2026.09.00"
    else                -> "2026.02.01"
}

android {
    namespace = "com.neurostyle.app"
    compileSdk = compileSdkVer

    defaultConfig {
        applicationId = "com.neurostyle.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val ks = System.getenv("NEURO_KEYSTORE_BASE64")
            signingConfig = if (ks != null && ks.isNotEmpty()) {
                signingConfigs.create("neuroRelease") {
                    storeFile = file("neuro-release.jks")
                    storePassword = System.getenv("NEURO_KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("NEURO_KEY_ALIAS")
                    keyPassword = System.getenv("NEURO_KEY_PASSWORD")
                }
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:$composeBomVer")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.8.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
