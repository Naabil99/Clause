package com.example.clauseapp.ui.workspace

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clauseapp.data.SampleData
import com.example.clauseapp.models.ChatMessage
import com.example.clauseapp.models.LegalDocument
import com.example.clauseapp.ui.workspace.chat.ChatPane
import com.example.clauseapp.ui.workspace.document.DocumentPane
@Composable
fun WorkspaceScreen(
    document: LegalDocument?,          // null = normal chatbot
    onCloseDocument: () -> Unit,
    modifier: Modifier = Modifier
) {
    // State lives here; the panes only receive it (like a smart/container component)
    val messages = remember { mutableStateListOf<ChatMessage>().apply { addAll(SampleData.messages) } }
    var highlightedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showDocumentOnPhone by rememberSaveable { mutableStateOf(false) }

    val sendMessage: (String) -> Unit = { text ->
        messages.add(ChatMessage(messages.size + 1, fromUser = true, text = text))
        messages.add(
            ChatMessage(
                messages.size + 1, fromUser = false,
                text = "Placeholder answer. The real AI comes in a later step.",
                citations = listOf("1"),
            )
        )
    }

    if (document === null) {

    } else {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            when {
                // Expanded: large tablet / desktop → document gets more space
                maxWidth >= 840.dp -> Row(Modifier.fillMaxSize()) {
                    DocumentPane(SampleData.contract, highlightedId, Modifier.weight(0.6f))
                    VerticalDivider()
                    ChatPane(messages, sendMessage, { highlightedId = it }, Modifier.weight(0.4f))
                }
                // Medium: small tablet / unfolded foldable → 50/50
                maxWidth >= 600.dp -> Row(Modifier.fillMaxSize()) {
                    DocumentPane(SampleData.contract, highlightedId, Modifier.weight(0.5f))
                    VerticalDivider()
                    ChatPane(messages, sendMessage, { highlightedId = it }, Modifier.weight(0.5f))
                }
                // Compact: phone → one pane at a time
                showDocumentOnPhone -> DocumentPane(
                    SampleData.contract, highlightedId,
                    onBack = { showDocumentOnPhone = false },
                )
                else -> ChatPane(
                    messages, sendMessage,
                    onCitationClick = { highlightedId = it; showDocumentOnPhone = true },
                )
            }
        }
    }
}