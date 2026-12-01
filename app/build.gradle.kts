import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.netmirror"
    compileSdk {
        version = release(37)
    }
    // TMDB is reached through the Cloudflare Worker in /tmdb-proxy, which holds the API key.
    // Put the Worker URL in local.properties, e.g.
    //   TMDB_PROXY_URL=https://netmirror-tmdb.<your-subdomain>.workers.dev
    val localProps = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) load(file.inputStream())
    }
    val tmdbProxyUrl = localProps.getProperty("TMDB_PROXY_URL")?.trim().orEmpty().ifEmpty {
        logger.warn("TMDB_PROXY_URL is not set in local.properties; TMDB requests will fail until it is.")
        "https://netmirror-tmdb.example.workers.dev"
    }
    if (!Regex("^https?://[^\\s/=]+(/.*)?$").matches(tmdbProxyUrl)) {
        throw GradleException(
            "TMDB_PROXY_URL in local.properties must look like " +
                "https://netmirror-tmdb.<subdomain>.workers.dev but is: $tmdbProxyUrl"
        )
    }
    val tmdbBaseUrl = tmdbProxyUrl.trimEnd('/') + "/3/"

    defaultConfig {
        applicationId = "com.example.netmirror"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Exposes BuildConfig.TMDB_BASE_URL (the Worker's /3/ endpoint) to Java classes
        buildConfigField("String", "TMDB_BASE_URL", "\"$tmdbBaseUrl\"")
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true   // Generates BuildConfig class
        dataBinding = true   // Enables XML Data Binding (<layout> tags)
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.browser)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    // <-- NEW: Networking (Retrofit + Gson)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    // <-- NEW: Image loading (Glide)
    implementation(libs.glide)
    // <-- NEW: Lists & Hero Slider
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    // <-- NEW: MVVM (ViewModel + LiveData)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    // <-- NEW: Local Database (Room)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    // In-app YouTube trailer player
    implementation(libs.youtube.player)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}