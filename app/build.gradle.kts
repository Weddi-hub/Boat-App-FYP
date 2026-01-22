plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.autoboat"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.autoboat"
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation ("com.google.android.material:material:1.6.0")
    implementation ("androidx.cardview:cardview:1.0.0")
    // Navigation components (corrected from "navigation.lv1")
    implementation ("androidx.navigation:navigation-ui:2.5.3")
    implementation ("androidx.navigation:navigation-fragment:2.5.3")

    // Other dependencies you might need
    implementation ("androidx.appcompat:appcompat:1.6.1")
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation ("androidx.drawerlayout:drawerlayout:1.2.0")

    // Firebase BoM (Bill of Materials)
    implementation (platform("com.google.firebase:firebase-bom:32.7.0"))

    // Firebase Authentication
    implementation ("com.google.firebase:firebase-auth")

    // Firebase Realtime Database (optional)
    implementation ("com.google.firebase:firebase-database")

    implementation("com.google.android.material:material:1.9.0")

    // Firebase Analytics (optional)
    implementation ("com.google.firebase:firebase-analytics")

    implementation ("com.google.firebase:firebase-storage-ktx")
    implementation ("com.github.bumptech.glide:glide:4.16.0") // For image loading
    annotationProcessor ("com.github.bumptech.glide:compiler:4.16.0")
}

