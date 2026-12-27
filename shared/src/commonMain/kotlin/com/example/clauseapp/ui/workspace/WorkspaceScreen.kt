package com.example.clauseapp.ui.workspace

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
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
import com.example.clauseapp.ui.icons.AppIcons
import com.example.clauseapp.ui.workspace.chat.ChatPane
import com.example.clauseapp.ui.workspace.document.DocumentPane
import com.example.clauseapp.ui.workspace.document.EmptyDocumentPane

@Composable
fun WorkspaceScreen(
    document: LegalDocument?,
    onCloseDocument: () -> Unit,
    onPickDocument: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val messages = remember(document?.id) {
        mutableStateListOf<ChatMessage>().apply { add(welcomeMessage(document)) }
    }
    var highlightedId by rememberSaveable(document?.id) { mutableStateOf<String?>(null) }
    var showDocumentOnPhone by rememberSaveable(document?.id) { mutableStateOf(false) }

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
            if (document != null && showDocumentOnPhone) {
                DocumentPane(
                    document = document,
                    highlightedId = highlightedId,
                    onBack = { showDocumentOnPhone = false },
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    CompactDocumentBar(
                        document = document,
                        onPickDocument = onPickDocument,
                        onViewDocument = { showDocumentOnPhone = true },
                        onCloseDocument = onCloseDocument,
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
                if (document == null) {
                    EmptyDocumentPane(
                        onPickDocument = onPickDocument,
                        contentPadding = contentPadding,
                        modifier = Modifier.weight(documentWeight),
                    )
                } else {
                    DocumentPane(
                        document = document,
                        highlightedId = highlightedId,
                        onClose = onCloseDocument,
                        contentPadding = contentPadding,
                        modifier = Modifier.weight(documentWeight),
                    )
                }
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
    document: LegalDocument?,
    onPickDocument: () -> Unit,
    onViewDocument: () -> Unit,
    onCloseDocument: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(AppIcons.Document, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            if (document == null) {
                Text(
                    "No document selected",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onPickDocument) { Text("Choose") }
            } else {
                Text(
                    document.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onViewDocument) { Text("View") }
                TextButton(onClick = onCloseDocument) { Text("Close") }
            }
        }
    }
}

// Plain functions (not @Composable): they just build data
private fun welcomeMessage(document: LegalDocument?) = ChatMessage(
    id = 1,
    fromUser = false,
    text = if (document == null) "Hi! Ask me anything, or choose a document to work on."
    else "I've read \"${document.title}\". Ask me anything about it.",
)

private fun fakeReply(id: Int, document: LegalDocument?) =
    if (document == null) {
        ChatMessage(id, fromUser = false, text = "Placeholder answer. Open a document to get answers with citations.")
    } else {
        ChatMessage(
            id, fromUser = false,
            text = "Placeholder answer based on \"${document.title}\". The real AI comes later.",
            // firstOrNull: no crash if a document has no paragraphs
            citations = listOfNotNull(document.paragraphs.firstOrNull()?.id),
        )
    }