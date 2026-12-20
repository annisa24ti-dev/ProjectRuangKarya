
plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.ruangkarya"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.ruangkarya"
        minSdk = 29
        targetSdk = 37

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "SUPABASE_URL",
                "\"https://uecctilpxcuiutntfnge.supabase.co/\""
            )

            buildConfigField(
                "String",
                "SUPABASE_KEY",
                "\"sb_publishable_L4aaVDX_5EoOPV0PujLSyQ_7gUBWmbf\""
            )
        }

        release {
            isMinifyEnabled = false

            buildConfigField(
                "String",
                "SUPABASE_URL",
                "\"https://uecctilpxcuiutntfnge.supabase.co/\""
            )

            buildConfigField(
                "String",
                "SUPABASE_KEY",
                "\"sb_publishable_L4aaVDX_5EoOPV0PujLSyQ_7gUBWmbf\""
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // Retrofit dan Gson
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    // Room Database
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")

    // Lifecycle Coroutine
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    // Image Loading
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // AndroidX
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)

    // Material Design
    implementation(libs.material)

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ViewPager2
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // CardView
    implementation("androidx.cardview:cardview:1.0.0")

    // Dots Indicator
    implementation("com.tbuonomo:dotsindicator:5.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
