plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

/*dependencies {
    // Core Filament
    "implementation"("com.google.android.filament:filament-android:1.48.0")
    // Utility per il caricamento di modelli (gltfio) e materiali
    "implementation"("com.google.android.filament:filament-utils-android:1.48.0")
    "implementation"("com.google.android.filament:gltfio-android:1.48.0")
}*/
dependencies {
    // Core Filament
    implementation("com.google.android.filament:filament-android:1.68.3")
    // glTF loader (the one causing your error)
    implementation("com.google.android.filament:gltfio-android:1.68.3")
    // Common utilities (often needed for setup)
    implementation("com.google.android.filament:filament-utils-android:1.68.3")
}

android {
    namespace = "com.example.filamentexample"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.filamentexample"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        ndk {
            // Meta Quest richiede arm64
            abiFilters.addAll(listOf("arm64-v8a"))
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}