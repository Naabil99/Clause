package com.example.clauseapp

import com.exampe.clauseapp.models.ChatEvent
import com.exampe.clauseapp.models.ChatRequest
import com.example.clauseapp.chat.ChatService
import com.example.clauseapp.chat.GroqClient
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.response.respondTextWriter
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun Application.configureRouting() {
    val store = DocumentStore()

    routing {
        get("/") { call.respondText("Clause API is running") }

        route("/documents") {
            // GET /documents → list of summaries
            get { call.respond(store.allSummaries()) }

            // GET /documents/{id} → one full document
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid id")

                val document = store.byId(id)
                    ?: return@get call.respond(HttpStatusCode.NotFound, "Document $id not found")

                call.respond(document)
            }
        }
        val chatService = ChatService(
            GroqClient(
                System.getenv("GROQ_API_KEY") ?: error("GROQ_API_KEY is not set")
            )
        )
        post("/chat") {
            val request = call.receive<ChatRequest>()
            if (request.question.isBlank() || request.question.length > 1000) {
                return@post call.respond(HttpStatusCode.BadRequest, "Invalid question")
            }
            val documentId = request.documentId
            val document = documentId?.let { store.byId(it) }
            if (documentId != null && document == null) {
                return@post call.respond(HttpStatusCode.NotFound, "Document not found")
            }

            call.respondTextWriter(ContentType.Text.EventStream) {
                chatService.answer(request, document).collect { event ->
                    write("data: ${Json.encodeToString(ChatEvent.serializer(), event)}\n\n")
                    flush()   // send this piece NOW, don't wait for the rest
                }
            }
        }
    }
}