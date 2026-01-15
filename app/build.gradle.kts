plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.taskplannerapp"
    compileSdk = 36


    defaultConfig {
        applicationId = "com.example.taskplannerapp"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // Core Android Libraries
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Navigation Component Libraries
    implementation("androidx.navigation:navigation-fragment:2.8.2")
    implementation("androidx.navigation:navigation-ui:2.8.2")

    // --- NEW DEPENDENCY FOR WRAPPING LAYOUT ---
    // This allows RecyclerView to lay out items horizontally and wrap to the next line.
    implementation("com.google.android.flexbox:flexbox:3.0.0")
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Testing Libraries
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}