plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt) // Apply Hilt plugin
    alias(libs.plugins.google.services) // Apply the plugin
    id("kotlin-kapt") // Add kotlin-kapt plugin
}

android {
    namespace = "com.rajdeep.flow"
    compileSdk = 35  // Updated to support newer AndroidX dependencies

    defaultConfig {
        applicationId = "com.rajdeep.flow"
        minSdk = 26  // Updated to support adaptive icons and modern Android features
        targetSdk = 34  // Android 14 - latest stable version for app behavior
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
    // Required for Hilt
    kapt {
        correctErrorTypes = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-process:2.7.0") // Added for ProcessLifecycleOwner
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // CameraX dependencies
    implementation("com.google.guava:guava:33.4.8-android") // Or the latest compatible version
    val cameraxVersion = "1.3.4" // Consider moving this to your version catalog (e.g., libs.versions.toml)
    implementation("androidx.camera:camera-core:${cameraxVersion}")
    implementation("androidx.camera:camera-camera2:${cameraxVersion}")
    implementation("androidx.camera:camera-lifecycle:${cameraxVersion}")
    implementation("androidx.camera:camera-view:${cameraxVersion}")

    implementation(libs.bundles.coroutines)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.coil.compose)

    implementation("androidx.glance:glance-appwidget:1.1.1") // Or the latest version
    // If you are using Glance with Material 3 theming
    implementation("androidx.glance:glance-material3:1.1.1") // Or the latest version

    implementation("androidx.room:room-runtime:2.6.1")
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.compose.material3)
    // implementation(libs.androidx.room.compiler.processing.testing) // Use the latest stable version - REMOVED
    kapt("androidx.room:room-compiler:2.6.1")         // For Kotlin annotation processing
    // Optional - Kotlin Extensions and Coroutines support for Room
    implementation("androidx.room:room-ktx:2.6.1")

    implementation("com.google.firebase:firebase-firestore-ktx") {
        exclude(group = "com.google.auto.value", module = "auto-value")
    }
    // If you haven't already, add the Firebase BOM (Bill of Materials)
    // to manage versions of Firebase libraries
    implementation(platform("com.google.firebase:firebase-bom:33.1.2")) // Use the latest BOM version

    implementation("com.google.firebase:firebase-auth-ktx")
    // If you haven't already, add the Firebase BOM (Bill of Materials)
    // to manage versions of Firebase libraries
    implementation(platform("com.google.firebase:firebase-bom:33.1.2")) // Use the latest BOM version

    implementation("com.google.firebase:firebase-messaging-ktx")
    // If you haven't already, add the Firebase BOM (Bill of Materials)
    // to manage versions of Firebase libraries
    implementation(platform("com.google.firebase:firebase-bom:33.1.2")) // Use the latest BOM version

    implementation("com.google.firebase:firebase-storage-ktx")
    // If you haven't already, add the Firebase BOM (Bill of Materials)
    // to manage versions of Firebase libraries
    implementation(platform("com.google.firebase:firebase-bom:33.1.2")) // Use the latest BOM version

    // Retrofit for HTTP API calls (Push notification backend)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")


    testImplementation("androidx.room:room-testing:2.6.1")

    // Hilt Dependencies
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-compiler:2.51.1")
    implementation(libs.hilt.navigation.compose) // Added this line

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}