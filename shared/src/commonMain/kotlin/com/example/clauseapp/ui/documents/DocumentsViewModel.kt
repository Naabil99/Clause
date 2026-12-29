package com.example.clauseapp.ui.documents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clauseapp.data.AppContainer
import com.example.clauseapp.data.DocumentRepository
import com.example.clauseapp.data.network.toUserMessage
import com.example.clauseapp.models.DocumentSummary
import com.example.clauseapp.ui.common.LoadState
import com.example.clauseapp.ui.common.loadCatching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class DocumentsViewModel(
    private val repository: DocumentRepository = AppContainer.documentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoadState<List<DocumentSummary>>>(LoadState.Loading)
    val uiState: StateFlow<LoadState<List<DocumentSummary>>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = LoadState.Loading
            _uiState.value = loadCatching { repository.getDocuments() }
        }
    }
}