plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.0"
}

android {
    namespace = "com.mahesh.facematch"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mahesh.facematch"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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

    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // No manual sourceSets config needed — AGP already merges sharedTest into test & androidTest
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    implementation(libs.material3.android)

    //Compose navigation
    implementation(libs.androidx.navigation.compose)

    // Jetpack Compose Dependencies
    implementation(libs.androidx.activity.compose) // For ComponentActivity.setContent
    implementation(libs.compose.material)         // Compose Material Design components (Buttons, Cards, etc.)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.junit.ktx)             // Core Compose UI elements
    debugImplementation(libs.androidx.compose.ui.tooling)    // Tools for previewing and inspecting Compose UIs
    implementation(libs.androidx.ui.tooling.preview.android) // For @Preview annotation
    implementation(libs.androidx.ui.graphics) // For @Preview annotation
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // CameraX Dependencies
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view) // For PreviewView if using CameraX with Views
    implementation(libs.camera.mlkit.vision) // For integrating CameraX with ML Kit Vision

    // ML Kit Dependencies
    implementation(libs.face.detection)
    implementation(libs.vision.common)

    //Tensor Flow
    implementation(libs.tensorflow.lite)
    implementation(libs.tensorflow.lite.support)

    implementation(libs.coil.compose)

    // --- JUnit ---

    testImplementation(libs.junit) // For local JVM unit tests
    androidTestImplementation(libs.junit) // For instrumented tests
    // --- AndroidX Espresso ---
    androidTestImplementation(libs.androidx.espresso.core)

    // --- AndroidX Test Core ---
    androidTestImplementation(libs.androidx.core)

    // --- AndroidX JUnit ---
    androidTestImplementation(libs.androidx.junit)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.exifinterface)

}