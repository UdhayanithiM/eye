plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android") version "1.9.0"
    id("com.google.devtools.ksp") version "1.9.0-1.0.13"
}

android {
    namespace = "com.example.ambieye"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.ambieye"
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

        // --- THIS IS THE FIX ---
        // Use 'isCoreLibraryDesugaringEnabled' for Kotlin DSL
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.activity:activity:1.8.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    implementation("de.hdodenhof:circleimageview:3.1.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // --- NEW DEPENDENCIES (Using KSP) ---
    implementation("androidx.room:room-runtime:2.6.1")

    // CHANGE 'kapt' to 'ksp'
    ksp("androidx.room:room-compiler:2.6.1")

    // Coroutines for background tasks
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // --- RETROFIT ---
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Gson Converter - For converting JSON to Java objects
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // --- THIS IS THE FIX (Kotlin DSL syntax) ---
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")
}