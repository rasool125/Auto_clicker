plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id ("kotlin-kapt")
}

android {
    namespace = "com.example.autoclicker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.autoclicker"
        minSdk = 24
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
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom)) // Includes most Compose libraries
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose) // Includes activity-ktx
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose.v277)
    implementation(libs.androidx.foundation.android)
    implementation(libs.androidx.animation.core.android)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
//    implementation(libs.androidx.material.icons.extended)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation (libs.lottie.compose)
    implementation (libs.androidx.lifecycle.runtime.ktx)

    implementation (libs.androidx.appcompat)

    implementation (libs.ui)
    implementation (libs.androidx.runtime)
    implementation (libs.androidx.lifecycle.runtime.ktx)


    implementation(libs.androidx.datastore.preferences)


    // Koin
    implementation( libs.koin.android.v403)
    implementation (libs.koin.androidx.compose.v403)

    // RoomDatabase
    // Room components
    implementation( "androidx.room:room-runtime:2.6.1")
    implementation ("androidx.room:room-ktx:2.6.1")
    kapt ("androidx.room:room-compiler:2.6.1")
    androidTestImplementation (libs.androidx.room.testing)

    implementation (libs.androidx.foundation)



    // Coil
    implementation( libs.coil.compose)

    // Lottie Animation
    implementation (libs.lottie.compose.v420)

    implementation( libs.gson)

    implementation ("com.google.accompanist:accompanist-pager:0.34.0")

    implementation ("com.google.accompanist:accompanist-systemuicontroller:0.34.0")



}