import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.ktor.clientCore)
            implementation(libs.ktor.clientContentNegotiation)
            implementation(libs.ktor.clientSerializationJson)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        val mobileMain by creating {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.divkit.multiplatform)
            }
        }
        androidMain.get().dependsOn(mobileMain)
        androidMain.dependencies {
            implementation(libs.ktor.clientAndroid)
            implementation(libs.growthbook)
            implementation(libs.growthbook.okhttp)
        }
        iosMain.get().dependsOn(mobileMain)
        iosMain.dependencies {
            implementation(libs.ktor.clientDarwin)
        }
    }
}

android {
    namespace = "io.jadu.sdui.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
