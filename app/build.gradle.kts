plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.markouzelac.privacyhardening"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.markouzelac.privacyhardening"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        // No telemetry, no analytics, no ad SDKs, no crash reporters.
        buildConfigField("boolean", "SMS_GUARD", "false")
    }

    flavorDimensions += "dist"
    productFlavors {
        // Default build: minimal permissions, Google Play policy friendly.
        create("standard") {
            dimension = "dist"
        }
        // Opt-in build that adds RECEIVE_SMS (+ optional READ_CONTACTS) for automatic SMS link alerts.
        // Google Play restricts SMS permissions to default SMS handlers, so this flavor is for
        // sideloading only. See README, "SMS link alerts".
        create("smsguard") {
            dimension = "dist"
            applicationIdSuffix = ".smsguard"
            versionNameSuffix = "-smsguard"
            buildConfigField("boolean", "SMS_GUARD", "true")
        }
    }

    signingConfigs {
        // Used only when the PHA_KEYSTORE env var points to a keystore (CI secrets or local).
        create("release") {
            val ks = System.getenv("PHA_KEYSTORE")
            if (!ks.isNullOrBlank()) {
                storeFile = file(ks)
                storePassword = System.getenv("PHA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PHA_KEY_ALIAS")
                keyPassword = System.getenv("PHA_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (!System.getenv("PHA_KEYSTORE").isNullOrBlank()) {
                signingConfigs.getByName("release")
            } else {
                // Fallback so the CI-built APK is installable by sideloading. See README, "Signing".
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    androidResources {
        generateLocaleConfig = true
    }
    packaging {
        resources.excludes += setOf("META-INF/*.kotlin_module", "DebugProbesKt.bin")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
