plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinSerialization)
    application
}

group = "com.example.clauseapp"
version = "1.0.0"

application {
    mainClass.set("com.example.clauseapp.ApplicationKt")
}

dependencies {
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)
    implementation(project(":core"))
    implementation(libs.ktor.serverContentNegotiation)
    implementation(libs.ktor.serializationKotlinxJson)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.postgresql)
    implementation(libs.hikari)
    implementation(libs.exposed.kotlinDatetime)
    implementation(libs.ktor.clientCore)
    implementation(libs.ktor.clientContentNegotiation)
    implementation(libs.ktor.clientOkhttp)
}