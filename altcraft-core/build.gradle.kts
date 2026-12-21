import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    `maven-publish`
}

group = "com.altcraft.kmp"
version = "1.0.0"

val bridgeRoot = rootProject.layout.projectDirectory.dir("ios-bridge/build")

val buildIosBridge by tasks.registering(Exec::class) {
    group = "build"
    description = "Builds the Swift bridge frameworks used by iOS cinterop."

    workingDir = rootProject.file("ios-bridge")
    commandLine("./build.sh")

    inputs.files(
        rootProject.file("ios-bridge/build.sh"),
        rootProject.file("Package.swift"),
        rootProject.file("ios-bridge/project.yml")
    )
    inputs.dir(rootProject.file("ios-bridge/Sources"))

    outputs.dir(rootProject.file("ios-bridge/build/AltcraftKmpBridge.xcframework"))
    outputs.dir(
        rootProject.file(
            "ios-bridge/build/device/Build/Products/Release-iphoneos/AltcraftKmpBridge.framework"
        )
    )
    outputs.dir(
        rootProject.file(
            "ios-bridge/build/simulator/Build/Products/Release-iphonesimulator/AltcraftKmpBridge.framework"
        )
    )
}

tasks.matching {
    it.name.startsWith("cinteropAltcraftKmpBridge")
}.configureEach {
    dependsOn(buildIosBridge)
}

kotlin {
    androidTarget {
        publishLibraryVariants("release")
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { target ->
        target.binaries.framework {
            baseName = "AltcraftCoreKmp"
            isStatic = true
        }

        target.compilations.getByName("main").cinterops.create("AltcraftKmpBridge") {
            defFile(project.file("src/iosMain/cinterop/AltcraftKmpBridge.def"))
            compilerOpts(
                "-fmodules",
                "-F${bridgeRoot.dir("simulator/Build/Products/Release-iphonesimulator").asFile.absolutePath}",
                "-F${bridgeRoot.dir("device/Build/Products/Release-iphoneos").asFile.absolutePath}"
            )
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.altcraft.android.core)
            implementation(libs.altcraft.android.push)
            implementation(libs.androidx.annotation)
            implementation(libs.androidx.startup)
            implementation(libs.kotlinx.coroutines.android)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

android {
    namespace = "com.altcraft.kmp.core"
    compileSdk = 35

    defaultConfig {
        minSdk = 25
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}
