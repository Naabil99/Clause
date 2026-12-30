package com.example.clauseapp.chat

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class GroqException(val status: Int, details: String) : Exception("Groq returned $status: $details")

// Only knows how to talk to Groq. Returns the answer as a Flow of small text pieces.
class GroqClient(private val apiKey: String) {

    // encodeDefaults: without it, fields that have a default value are left out of the JSON
    private val groqJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(groqJson) }
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            socketTimeoutMillis = 60_000
        }
    }

    fun stream(messages: List<GroqMessage>): Flow<String> = flow {
        client.preparePost("https://api.groq.com/openai/v1/chat/completions") {
            bearerAuth(apiKey)
            contentType(ContentType.Application.Json)
            setBody(GroqRequest(messages = messages))
        }.execute { response ->
            if (!response.status.isSuccess()) {
                throw GroqException(response.status.value, response.bodyAsText())
            }
            val body = response.bodyAsChannel()
            while (true) {
                val line = body.readUTF8Line() ?: break           // null = connection closed
                if (!line.startsWith("data:")) continue           // empty separator lines
                val data = line.removePrefix("data:").trim()
                if (data == "[DONE]") break                       // Groq's end marker

                val chunk = groqJson.decodeFromString(GroqChunk.serializer(), data)
                val text = chunk.choices.firstOrNull()?.delta?.content
                if (!text.isNullOrEmpty()) emit(text)
            }
        }
    }
}

@Serializable
data class GroqMessage(val role: String, val content: String)     // role: system / user / assistant

@Serializable
private data class GroqRequest(
    val messages: List<GroqMessage>,
    val model: String = "openai/gpt-oss-120b",
    val stream: Boolean = true,
    val temperature: Double = 0.2,                                // low = more factual, less creative
    @SerialName("max_completion_tokens") val maxCompletionTokens: Int = 1500,
    @SerialName("reasoning_effort") val reasoningEffort: String = "low",
    @SerialName("include_reasoning") val includeReasoning: Boolean = false,
)

@Serializable
private data class GroqChunk(val choices: List<GroqChoice> = emptyList())

@Serializable
private data class GroqChoice(val delta: GroqDelta = GroqDelta())

@Serializable
private data class GroqDelta(val content: String? = null)