package com.example.clauseapp.data.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// One configured client for the whole app (like a configured Angular HttpClient + interceptors)
fun createHttpClient(): HttpClient = HttpClient {
    // 4xx / 5xx responses throw an exception instead of returning silently
    expectSuccess = true

    // JSON <-> Kotlin objects. ignoreUnknownKeys: if the server adds a field later, the app won't crash
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }

    // The free server can take ~1 minute to wake up, so allow a long timeout
    install(HttpTimeout) {
        requestTimeoutMillis = 120_000
        socketTimeoutMillis = 70_000
    }

    // Base URL per platform (see ApiConfig.kt), so calls can use "documents"
    defaultRequest { url(apiBaseUrl) }
}

// Turns technical errors into messages a user can understand
fun Throwable.toUserMessage(): String = when (this) {
    is HttpRequestTimeoutException -> "The server took too long to respond. Please try again."
    is ResponseException -> "The server returned an error (${response.status.value})."
    else -> "Couldn't reach the server. Check your connection and try again."
}