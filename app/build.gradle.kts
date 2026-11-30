import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

fun sha256(s: String): String =
    MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

// Password: GitHub Secret APP_PASSWORD  ya  secrets/password.txt (gitignored). Plain text APK me nahi jata, sirf hash.
val pwFile = rootProject.file("secrets/password.txt")
val envPw: String? = System.getenv("APP_PASSWORD")
val appPassword: String = when {
    !envPw.isNullOrBlank() -> envPw.trim()
    pwFile.exists() && pwFile.readText().isNotBlank() -> pwFile.readText().trim()
    else -> "CHANGE_ME"
}

android {
    namespace = "com.tanu.alarm"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.tanu.alarm"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "PW_HASH", "\"${sha256("tanu-salt:$appPassword")}\"")
    }
    buildTypes {
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
}
