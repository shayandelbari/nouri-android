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

        // Stripe's publishable key (pk_test_... while developing), for the payment sheet. It can only
        // start payments the backend created, so it's not a secret, but each machine sets its own in
        // local.properties instead of git, like the backend's keys:
        //     nouri.stripePublishableKey=pk_test_...
        // Empty = payments are off: the app says so instead of opening the sheet.
        val stripePublishableKey = localProperties.getProperty("nouri.stripePublishableKey", "")
        buildConfigField("String", "STRIPE_PUBLISHABLE_KEY", "\"$stripePublishableKey\"")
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
        // Generates BuildConfig.java, which holds the API_BASE_URL and STRIPE_PUBLISHABLE_KEY fields above.
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    // NavigationUI: connects the client's bottom menu to its tabs (selected item, back stack per tab)
    implementation(libs.navigation.ui)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)

    // Calling our backend: Retrofit turns a Java interface into HTTP calls, Gson converts JSON
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Glide: downloads and caches images from a URL (restaurant logos from Firebase Storage)
    implementation(libs.glide)

    // Stripe: its payment sheet takes the card (or Google Pay) for an order; our backend creates the payment
    implementation(libs.stripe.android)

    // Firebase: the BoM picks compatible versions for every Firebase library below
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    // Push notifications: Firebase Cloud Messaging delivers the backend's notifications to the phone,
    // and the Installation ID is how the backend addresses this phone (PUT /api/me/devices/{id})
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.installations)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}