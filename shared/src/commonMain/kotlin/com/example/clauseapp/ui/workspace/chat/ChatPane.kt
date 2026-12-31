package com.example.clauseapp.ui.workspace.chat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.exampe.clauseapp.models.ChatMessage
import com.example.clauseapp.ui.common.StatusBarFade
import com.example.clauseapp.ui.common.bounceWhenShort
import com.example.clauseapp.ui.common.canScroll
import com.example.clauseapp.ui.icons.AppIcons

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

    val density = LocalDensity.current
    var inputBarHeight by remember { mutableStateOf(0.dp) }
    val topPadding = contentPadding.calculateTopPadding()

    Box(modifier.fillMaxHeight()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().bounceWhenShort(listState),
            userScrollEnabled = listState.canScroll,
            contentPadding = PaddingValues(
                start = 12.dp, end = 12.dp,
                top = 12.dp + topPadding,
                bottom = inputBarHeight,
            ),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
        ) {
            items(messages.asReversed(), key = { it.id }) { msg ->
                MessageBubble(msg, onCitationClick)
            }
        }
        StatusBarFade(topPadding)
        val background = MaterialTheme.colorScheme.surface
        Row(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { size -> inputBarHeight = with(density) { size.height.toDp() } }
                .background(Brush.verticalGradient(listOf(background.copy(alpha = 0f), background)))
                .windowInsetsPadding(
                    WindowInsets(bottom = contentPadding.calculateBottomPadding()).union(
                        WindowInsets.ime
                    )
                )
                .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            TextField(
                value = input,
                onValueChange = { input = it.take(1000) },
                placeholder = { Text("Ask a question…") },
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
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
            FilledIconButton(
                onClick = { if (isAnswering) onStop() else send() },
                enabled = isAnswering || (canSend && input.isNotBlank()),
                modifier = Modifier.padding(bottom = 4.dp).size(48.dp),
            ) {
                Icon(
                    imageVector = if (isAnswering) AppIcons.Stop else AppIcons.Send,
                    contentDescription = if (isAnswering) "Stop" else "Send",
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, onCitationClick: (String) -> Unit) {
    val bubbleColor = when {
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
