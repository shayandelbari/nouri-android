import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
}

// Optional per-machine settings from local.properties. That file is never committed (each machine
// has its own, Android Studio creates it), so settings here can differ between teammates.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.shayanalejandra.nouri"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.shayanalejandra.nouri"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Where the debug app finds the backend. Default: 10.0.2.2, the emulator's built-in
            // address for the computer it runs on. To use something else on YOUR machine only,
            // add a line to local.properties, e.g. for a real phone or when 10.0.2.2 times out:
            //     nouri.apiBaseUrl=http://localhost:8080/
            // (localhost also needs `adb reverse tcp:8080 tcp:8080` after each emulator start.)
            val apiBaseUrl = localProperties.getProperty("nouri.apiBaseUrl", "http://10.0.2.2:8080/")
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        }
        release {
            // TODO: the deployed backend's address. .invalid is a reserved domain that never resolves.
            buildConfigField("String", "API_BASE_URL", "\"https://api.nouri.invalid/\"")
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
        viewBinding = true
        // Generates BuildConfig.java, which holds the API_BASE_URL fields above.
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)

    // Calling our backend: Retrofit turns a Java interface into HTTP calls, Gson converts JSON
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Firebase: the BoM picks compatible versions for every Firebase library below
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}