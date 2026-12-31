package com.example.clauseapp.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exampe.clauseapp.models.ChatEvent
import com.exampe.clauseapp.models.ChatMessage
import com.exampe.clauseapp.models.ChatRequest
import com.exampe.clauseapp.models.ChatTurn
import com.exampe.clauseapp.models.LegalDocument
import com.example.clauseapp.data.AppContainer
import com.example.clauseapp.data.DocumentRepository
import com.example.clauseapp.data.network.ChatApi
import com.example.clauseapp.data.network.toUserMessage
import com.example.clauseapp.ui.common.LoadState
import com.example.clauseapp.ui.common.loadCatching
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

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
    private val chatApi: ChatApi = AppContainer.chatApi,
) : ViewModel() {

    private val _documentState = MutableStateFlow<DocumentState>(DocumentState.None)
    val documentState: StateFlow<DocumentState> = _documentState.asStateFlow()

    private var lastMessageId = 0
    private val _messages = MutableStateFlow(listOf(welcomeMessage(null)))
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private var documentJob: Job? = null
    private var chatJob: Job? = null
    fun open(idDocument: Int) {
        val current = _documentState.value
        if (current is DocumentState.Selected && current.id == idDocument && current.load !is LoadState.Error) return
        documentJob?.cancel()
        _messages.value = emptyList()
        viewModelScope.launch {
            _documentState.value = DocumentState.Selected(idDocument, LoadState.Loading)
            val result = loadCatching { repository.getDocument(idDocument) }
            _documentState.value = DocumentState.Selected(idDocument, result)
            if (result is LoadState.Success) {
                _messages.value = listOf(welcomeMessage(result.data))
            }
        }
    }

    fun close() {
        documentJob?.cancel()
        chatJob?.cancel()
        _documentState.value = DocumentState.None
        _messages.value = listOf(welcomeMessage(null))
    }

    fun retry() {
        val current = _documentState.value
        if (current is DocumentState.Selected) open(current.id)
    }

    fun send(text: String) {
        if (_messages.value.any { it.isStreaming }) return

        val request = ChatRequest(
            documentId = _documentState.value.selectedId,
            question = text,
            history = history(),
        )
        val question = ChatMessage(id = nextId(), fromUser = true, text = text)
        val reply = ChatMessage(id = nextId(), fromUser = false, text = "", isStreaming = true)
        _messages.update { it + question + reply }

        chatJob = viewModelScope.launch {
            try {
                chatApi.ask(request)
                    .collect { event ->                          // runs once per event
                        updateMessage(reply.id) { message ->
                            when (event) {
                                is ChatEvent.Delta -> message.copy(text = message.text + event.text)
                                is ChatEvent.Citations -> message.copy(citations = event.paragraphIds)
                                is ChatEvent.Error -> message.failed(event.message)
                                ChatEvent.Done -> message.copy(isStreaming = false)
                            }
                        }
                    }
                // The connection closed without Done or Error: the answer was cut off
                updateMessage(reply.id) {
                    if (it.isStreaming) it.failed("The connection was interrupted.") else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateMessage(reply.id) { it.failed(e.toUserMessage()) }
            }
        }
    }

    // Cancelling the coroutine also closes the connection to the server
    fun stopAnswer() {
        chatJob?.cancel()
        _messages.update { list ->
            list.map { message ->
                if (!message.isStreaming) message
                else message.copy(text = message.text.ifEmpty { "Stopped." }, isStreaming = false)
            }
        }
    }

    // Replaces one message in the list with a changed copy
    private fun updateMessage(id: Int, change: (ChatMessage) -> ChatMessage) {
        _messages.update { list -> list.map { if (it.id == id) change(it) else it } }
    }

    // Keeps the text that already arrived and adds the error below it
    private fun ChatMessage.failed(reason: String) = copy(
        text = if (text.isEmpty()) reason else "$text\n\n$reason",
        isStreaming = false,
        isError = true,
    )

    private fun history(): List<ChatTurn> = _messages.value
        .dropWhile { !it.fromUser }                                              // skip the welcome message
        .filter { !it.isError }
        .takeLast(6)
        .map { ChatTurn(it.fromUser, it.text) }

    private fun nextId(): Int = ++lastMessageId

    private fun welcomeMessage(document: LegalDocument?) = ChatMessage(
        id = nextId(),
        fromUser = false,
        text = if (document == null) "Hi! Ask me anything, or choose a document to work on."
        else "I've opened \"${document.title}\". Ask me anything about it.",
    )
}