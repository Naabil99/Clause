import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    // Used by the server, desktop and Android
    jvm { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } }

    // Must match the iOS targets in shared/build.gradle.kts
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.serializationJson)
        }
    }
}