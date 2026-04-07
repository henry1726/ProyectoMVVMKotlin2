plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "com.example.proyectomvvmkotlin2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.proyectomvvmkotlin2"
        minSdk = 21
        targetSdk = 35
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
        viewBinding = true
        dataBinding = true
    }

    kapt {
        correctErrorTypes = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation (libs.androidx.legacy.support.v4)
    implementation (libs.androidx.fragment.ktx)

    // Retrofit
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)

    // Imagen (Coil)
    implementation(libs.coil.kt)

    // Imagen (Glide)
    implementation(libs.glide.core)
    kapt(libs.glide.compiler)

    //Dependencias de Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    // Esta es vital para conectar Room con Paging 3
    implementation(libs.androidx.room.paging)

    // Paging 3
    implementation(libs.androidx.paging.runtime)

    // --- HILT ---
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler) // Cambiar a ksp si usas ksp

    // --- WORK MANAGER ---
    implementation(libs.androidx.work.runtime.ktx)

    // --- INTEGRACIÓN HILT + WORKER ---
    implementation(libs.hilt.work)
    kapt(libs.androidx.hilt.compiler) // El compilador de hilt-work es distinto al de hilt-android

    // --- UBICACIÓN ---
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)
}