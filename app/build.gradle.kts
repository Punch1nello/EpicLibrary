plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val updateManifestUrl = providers.gradleProperty("epicUpdateManifestUrl").orNull.orEmpty()
val escapedUpdateManifestUrl = updateManifestUrl.replace("\\", "\\\\").replace("\"", "\\\"")
val epicClientId = providers.gradleProperty("epicClientId")
    .orElse(providers.environmentVariable("EPIC_CLIENT_ID"))
    .orElse("34a02cf8f4414e29b15921876da36f9a").get()
val escapedEpicClientId = epicClientId.replace("\\", "\\\\").replace("\"", "\\\"")
val epicTokenProxyUrl = providers.gradleProperty("epicTokenProxyUrl")
    .orElse(providers.environmentVariable("EPIC_TOKEN_PROXY_URL")).orNull.orEmpty()
val escapedEpicTokenProxyUrl = epicTokenProxyUrl.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.epiclibrary.mobile"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }

    defaultConfig {
        applicationId = "com.epiclibrary.mobile"
        minSdk = 26
        targetSdk = 37
        versionCode = 32
        versionName = "1.0"
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$escapedUpdateManifestUrl\"")
        buildConfigField("String", "EPIC_CLIENT_ID", "\"$escapedEpicClientId\"")
        buildConfigField("String", "EPIC_TOKEN_PROXY_URL", "\"$escapedEpicTokenProxyUrl\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
        
    debugImplementation("androidx.compose.ui:ui-tooling")
}
