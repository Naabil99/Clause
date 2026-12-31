package com.example.clauseapp.data

import com.exampe.clauseapp.models.DocumentSummary
import com.exampe.clauseapp.models.LegalDocument
import com.example.clauseapp.data.network.ChatApi
import com.example.clauseapp.data.network.DocumentApi
import com.example.clauseapp.data.network.createHttpClient

// The single place the app asks for documents (like an Angular service).
// ViewModels don't know if data comes from the network or the cache.
class DocumentRepository(
    private val api: DocumentApi = DocumentApi(),
) {
    // Full documents already downloaded. Only touched from the main thread (viewModelScope),
    // so a plain map is fine here.
    private val documentCache = mutableMapOf<Int, LegalDocument>()

    suspend fun getDocuments(): List<DocumentSummary> = api.getDocuments()

    // Second time you open the same document: instant, no network call
    suspend fun getDocument(id: Int): LegalDocument =
        documentCache[id] ?: api.getDocument(id).also { documentCache[id] = it }
}

// Very simple "dependency injection": one shared repository for the whole app.
// (Later this could be replaced by a DI library like Koin.)
object AppContainer {
    private val httpClient by lazy { createHttpClient() }
    val documentRepository by lazy { DocumentRepository(DocumentApi(httpClient)) }

    val chatApi by lazy { ChatApi(httpClient) }
}