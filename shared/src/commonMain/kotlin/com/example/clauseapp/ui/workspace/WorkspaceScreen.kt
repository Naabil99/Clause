package com.example.clauseapp.ui.workspace

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clauseapp.models.ChatMessage
import com.example.clauseapp.models.LegalDocument
import com.example.clauseapp.ui.common.LoadState
import com.example.clauseapp.ui.workspace.chat.ChatPane
import com.example.clauseapp.ui.workspace.document.DocumentPane
import com.example.clauseapp.ui.workspace.document.EmptyDocumentPane

@Composable
fun WorkspaceScreen(
    documentState: DocumentState,
    onCloseDocument: () -> Unit,
    onRetryDocument: () -> Unit,
    onPickDocument: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val document = documentState.loadedDocument
    val messages = remember(document?.id) {
        mutableStateListOf<ChatMessage>().apply { add(welcomeMessage(document)) }
    }
    var highlightedId by rememberSaveable(documentState.selectedId) { mutableStateOf<String?>(null) }
    var showDocumentOnPhone by rememberSaveable { mutableStateOf(false) }

    val sendMessage: (String) -> Unit = { text ->
        messages += ChatMessage(messages.size + 1, fromUser = true, text = text)
        messages += fakeReply(messages.size + 1, document)
    }
    val openCitation: (String) -> Unit = { id ->
        highlightedId = id
        showDocumentOnPhone = true // ignored on tablets, where both panes are visible
    }

    BoxWithConstraints(modifier) {
        val isCompact = maxWidth < 600.dp
        val documentWeight by animateFloatAsState(if (maxWidth >= 840.dp) 0.6f else 0.5f)
        if (isCompact) {
            // PHONE: one pane at a time
            if (documentState is DocumentState.Selected && showDocumentOnPhone) {
                DocumentArea(
                    documentState = documentState,
                    highlightedId = highlightedId,
                    onPickDocument = onPickDocument,
                    onCloseDocument = onCloseDocument,
                    onRetry = onRetryDocument,
                    onBack = { showDocumentOnPhone = false },                        // NEW
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    CompactDocumentBar(
                        documentState = documentState,
                        onPickDocument = onPickDocument,
                        onViewDocument = { showDocumentOnPhone = true },
                        onCloseDocument = onCloseDocument,
                        onRetry = onRetryDocument,
                    )
                    ChatPane(
                        messages = messages,
                        onSend = sendMessage,
                        onCitationClick = openCitation,
                        contentPadding = contentPadding,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            // TABLET / DESKTOP: document (or empty state) + chat side by side
            Row(Modifier.fillMaxSize()) {
                DocumentArea(
                    documentState = documentState,
                    highlightedId = highlightedId,
                    onPickDocument = onPickDocument,
                    onCloseDocument = onCloseDocument,
                    onRetry = onRetryDocument,
                    contentPadding = contentPadding,
                    modifier = Modifier.weight(documentWeight),
                )
                VerticalDivider()
                ChatPane(
                    messages = messages,
                    onSend = sendMessage,
                    onCitationClick = openCitation,
                    contentPadding = contentPadding,
                    modifier = Modifier.weight(1f - documentWeight),
                )
            }
        }
    }
}

// Phone only: a thin bar above the chat showing which document is active
@Composable
private fun CompactDocumentBar(
    documentState: DocumentState,
    onPickDocument: () -> Unit,
    onViewDocument: () -> Unit,
    onCloseDocument: () -> Unit,
    onRetry: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (documentState) {
                DocumentState.None -> {
                    BarText("No document selected")
                    TextButton(onClick = onPickDocument) { Text("Choose") }
                }

                is DocumentState.Selected -> when (val load = documentState.load) {
                    LoadState.Loading -> {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        BarText("Opening document…")
                    }

                    is LoadState.Error -> {
                        BarText("Couldn't open the document")
                        TextButton(onClick = onRetry) { Text("Retry") }
                        TextButton(onClick = onCloseDocument) { Text("Close") }
                    }

                    is LoadState.Success -> {
                        BarText(load.data.title)
                        TextButton(onClick = onViewDocument) { Text("View") }
                        TextButton(onClick = onCloseDocument) { Text("Close") }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.BarText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
    )
}

private fun welcomeMessage(document: LegalDocument?) = ChatMessage(
    id = 1,
    fromUser = false,
    text = if (document == null) "Hi! Ask me anything, or choose a document to work on."
    else "I've read \"${document.title}\". Ask me anything about it.",
)

private fun fakeReply(id: Int, document: LegalDocument?) =
    if (document == null) {
        ChatMessage(
            id,
            fromUser = false,
            text = "Placeholder answer. Open a document to get answers with citations."
        )
    } else {
        ChatMessage(
            id, fromUser = false,
            text = "Placeholder answer based on \"${document.title}\". The real AI comes later.",
            citations = listOfNotNull(document.paragraphs.firstOrNull()?.id),
        )
    }


@Composable
private fun DocumentArea(
    documentState: DocumentState,
    highlightedId: String?,
    onPickDocument: () -> Unit,
    onCloseDocument: () -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier,
    onBack: (() -> Unit)? = null,
) {
    when (documentState) {
        DocumentState.None -> EmptyDocumentPane(onPickDocument, modifier, contentPadding)

        is DocumentState.Selected -> when (val load = documentState.load) {
            LoadState.Loading -> PaneMessage(modifier) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Opening document…")
            }

            is LoadState.Error -> PaneMessage(modifier) {
                Text("Couldn't open the document", style = MaterialTheme.typography.titleMedium)
                Text(load.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onRetry) { Text("Try again") }
                if (onBack != null) {
                    TextButton(onClick = onBack) { Text("← Back to chat") }
                }
            }

            is LoadState.Success -> DocumentPane(
                document = load.data,
                highlightedId = highlightedId,
                onBack = onBack,
                onClose = if (onBack == null) onCloseDocument else null,
                contentPadding = contentPadding,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun PaneMessage(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxHeight().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}