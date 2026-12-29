package com.example.clauseapp.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clauseapp.data.AppContainer
import com.example.clauseapp.data.DocumentRepository
import com.example.clauseapp.models.LegalDocument
import com.example.clauseapp.ui.common.LoadState
import com.example.clauseapp.ui.common.loadCatching
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DocumentState {
    data object None : DocumentState
    data class Selected(val id: Int, val load: LoadState<LegalDocument>) : DocumentState
}

val DocumentState.loadedDocument: LegalDocument?
    get() = ((this as? DocumentState.Selected)?.load as? LoadState.Success)?.data

val DocumentState.selectedId: Int?
    get() = (this as? DocumentState.Selected)?.id

class WorkspaceViewModel(
    private val repository: DocumentRepository = AppContainer.documentRepository,
) : ViewModel() {

    private val _documentState = MutableStateFlow<DocumentState>(DocumentState.None)
    val documentState: StateFlow<DocumentState> = _documentState.asStateFlow()
    private var loadJob: Job? = null
    fun open(idDocument: Int) {
        loadJob?.cancel()
        viewModelScope.launch {
            _documentState.value = DocumentState.Selected(idDocument, LoadState.Loading)
            _documentState.value = DocumentState.Selected(
                idDocument,
                loadCatching { repository.getDocument(idDocument) })
        }
    }

    fun close() {
        loadJob?.cancel()
        _documentState.value = DocumentState.None
    }

    fun retry() {
        val current = _documentState.value
        if (current is DocumentState.Selected) open(current.id)
    }
}