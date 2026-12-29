package com.example.clauseapp.data.network

import com.example.clauseapp.models.DocumentSummary
import com.example.clauseapp.models.LegalDocument
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

// Only knows HOW to call the endpoints. No caching, no UI logic.
class DocumentApi(
    private val client: HttpClient = createHttpClient(),
) {
    // GET /documents
    suspend fun getDocuments(): List<DocumentSummary> =
        client.get("documents").body()

    // GET /documents/{id}
    suspend fun getDocument(id: Int): LegalDocument =
        client.get("documents/$id").body()
}