plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.aplikasibuaatarumahmakan"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.aplikasibuaatarumahmakan"
        minSdk = 33
        targetSdk = 36

        val ciVersionCode = project.findProperty("versionCode")?.toString()?.toIntOrNull() ?: 1
        val ciVersionName = project.findProperty("versionName")?.toString() ?: "1.0"

        versionCode = ciVersionCode
        versionName = ciVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
