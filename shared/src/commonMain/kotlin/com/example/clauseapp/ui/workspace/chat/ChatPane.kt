package com.example.clauseapp.ui.workspace.chat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.key.*
import com.exampe.clauseapp.models.ChatMessage

@Composable
fun ChatPane(
    messages: List<ChatMessage>,
    canSend: Boolean,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onCitationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isAnswering = messages.any { it.isStreaming }

    val send = {
        if (canSend && input.isNotBlank()) {
            onSend(input.trim())
            input = ""
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(0)
    }

    Column(modifier.fillMaxHeight()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
        ) {
            items(messages.asReversed(), key = { it.id }) { msg ->
                MessageBubble(msg, onCitationClick)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(contentPadding).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.take(1000) },
                placeholder = { Text("Ask a question…") },
                modifier = Modifier.weight(1f).heightIn(max = 150.dp).onPreviewKeyEvent { event ->
                    val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
                    if (isEnter && event.type == KeyEventType.KeyDown && !event.isShiftPressed) {
                        send()
                        true
                    } else {
                        false
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            if (isAnswering) {
                Button(onClick = onStop) { Text("Stop") }
            } else {
                Button(
                    enabled = canSend && input.isNotBlank(),
                    onClick = { send() }
                ) { Text("Send") }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, onCitationClick: (String) -> Unit) {
    val bubbleColor =
        when {
            msg.isError -> MaterialTheme.colorScheme.errorContainer
            msg.fromUser -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        }

    var hasAppeared by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (hasAppeared) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!hasAppeared) {
            progress.animateTo(1f, tween(durationMillis = 250, easing = FastOutSlowInEasing))
            hasAppeared = true
        }
    }

    Column(
        Modifier.fillMaxWidth().graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = (1f - p) * 24.dp.toPx()
            scaleX = 0.92f + 0.08f * p
            scaleY = 0.92f + 0.08f * p
            transformOrigin = TransformOrigin(if (msg.fromUser) 1f else 0f, 1f)
        },
        horizontalAlignment = if (msg.fromUser) Alignment.End else Alignment.Start,
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 480.dp),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(if (msg.isStreaming && msg.text.isEmpty()) "Thinking…" else msg.text)
                if (msg.citations.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        msg.citations.forEach { id ->
                            AssistChip(onClick = { onCitationClick(id) }, label = { Text("§$id") })
                        }
                    }
                }
            }
        }
    }
}
