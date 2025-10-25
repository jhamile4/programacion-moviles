plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.tecsup.sem10"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tecsup.sem10"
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

// Dependencias base (usando libs. si ya existen)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // --- Eliminar: implementation(libs.firebase.appdistribution.gradle) ---

    // Retrofit y Coroutines (Según el Lab)
    implementation("com.squareup.retrofit2:retrofit:2.9.0") // [cite: 153]
    implementation("com.squareup.retrofit2:converter-gson:2.9.0") // [cite: 154]
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1") // [cite: 156]

    // ViewModel Compose (Según el Lab, si no está en libs)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7") // [cite: 150, 151]

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

}