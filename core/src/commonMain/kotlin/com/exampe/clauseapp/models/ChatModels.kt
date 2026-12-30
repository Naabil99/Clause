package com.exampe.clauseapp.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// What the app sends to POST /chat
@Serializable
data class ChatRequest(
    val documentId: Int?,              // null = plain chatbot, no document
    val question: String,
    val history: List<ChatTurn>,       // previous messages, so "explain that again" works
)

@Serializable
data class ChatTurn(val fromUser: Boolean, val text: String)

// What the server sends back, one small event at a time.
// @SerialName is the "type" field in the JSON: {"type":"delta","text":"Hel"}
@Serializable
sealed interface ChatEvent {
    @Serializable
    @SerialName("delta")
    data class Delta(val text: String) : ChatEvent                      // the next piece of the answer

    @Serializable
    @SerialName("citations")
    data class Citations(val paragraphIds: List<String>) : ChatEvent    // the § chips

    @Serializable
    @SerialName("error")
    data class Error(val message: String) : ChatEvent

    @Serializable
    @SerialName("done")
    data object Done : ChatEvent                                        // the answer is complete
}