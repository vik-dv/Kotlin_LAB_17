plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.sunmap"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.sunmap"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        viewBinding = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    //
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    //implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("org.maplibre.gl:android-sdk-opengl:13.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    // Карты 2ГИС
    implementation("ru.dgis.sdk:sdk-map:14.0.0")

    // AppCompat
    implementation("androidx.appcompat:appcompat:1.8.0")

    // Lifecycle и Coroutines
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")

    // Material Design
    implementation("com.google.android.material:material:1.14.0")

    // ConstraintLayout и MotionLayout
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
}