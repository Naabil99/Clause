package com.example.clauseapp.data

import com.example.clauseapp.data.network.DocumentApi
import com.example.clauseapp.models.DocumentSummary
import com.example.clauseapp.models.LegalDocument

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
    val documentRepository: DocumentRepository by lazy { DocumentRepository() }
}