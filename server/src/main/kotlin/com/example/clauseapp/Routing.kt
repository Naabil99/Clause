package com.example.clauseapp

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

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
    }
}