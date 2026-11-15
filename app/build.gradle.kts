plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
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
            // Reaches the backend on your computer through an adb tunnel. After starting the
            // emulator (or plugging in a phone), run once on the computer:
            //     adb reverse tcp:8080 tcp:8080
            // (10.0.2.2, the emulator's built-in route to the computer, timed out on our setup.)
            buildConfigField("String", "API_BASE_URL", "\"http://localhost:8080/\"")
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