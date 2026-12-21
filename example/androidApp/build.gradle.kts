import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    namespace = "com.altcraft.example.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.altcraft.kmp.app"
        minSdk = 25
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":example:shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.altcraft.android.core)
    implementation(libs.altcraft.android.push)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}
