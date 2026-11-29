import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Local-only settings (local.properties, not committed). See "Alert log server" in README.md.
//   blumen.apiBaseUrl=http://192.168.1.10:8080   (a real phone: the computer's Wi-Fi address)
//   blumen.demoEmail=demo.user123@example.test   (a seeded demo user; password is "password")
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun local(key: String, default: String = "") = localProps.getProperty(key, default)
fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.blumen.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.blumen.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        // The alert log server. The nearby alert never depends on it.
        debug {
            // 10.0.2.2 is the computer as seen from the emulator.
            buildConfigField("String", "API_BASE_URL", quoted(local("blumen.apiBaseUrl", "http://10.0.2.2:8080")))
            // Debug-only demo sign-in. Never set in release builds.
            buildConfigField("String", "DEMO_EMAIL", quoted(local("blumen.demoEmail")))
            buildConfigField("String", "DEMO_PASSWORD", quoted(local("blumen.demoPassword", "password")))
        }
        release {
            isMinifyEnabled = false
            // No server and no sign-in yet in release: reporting stays off.
            buildConfigField("String", "API_BASE_URL", "\"\"")
            buildConfigField("String", "DEMO_EMAIL", "\"\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.junit)
}
