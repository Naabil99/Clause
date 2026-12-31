package com.example.clauseapp.data.network

import com.exampe.clauseapp.models.ChatEvent
import com.exampe.clauseapp.models.ChatRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class ChatApi(private val client: HttpClient) {

    // Not suspend: it returns a Flow (many values over time), like an Observable in Angular.
    // Nothing is sent until someone calls collect { }, the same as subscribe().
    fun ask(request: ChatRequest): Flow<ChatEvent> = flow {
        client.preparePost("chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.execute { response ->
            val body = response.bodyAsChannel()              // the body while it is still arriving
            while (true) {
                val line =
                    body.readUTF8Line() ?: break      // waits for the next line; null = finished
                if (!line.startsWith("data:")) continue      // skip the empty lines between events
                val json = line.removePrefix("data:").trim()
                emit(
                    Json.decodeFromString(
                        ChatEvent.serializer(),
                        json
                    )
                )   // like subject.next(...)
            }
        }
    }
}