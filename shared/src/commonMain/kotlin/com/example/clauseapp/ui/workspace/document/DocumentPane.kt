package com.example.clauseapp.ui.workspace.document

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.clauseapp.models.LegalDocument


@Composable
fun DocumentPane(
    document: LegalDocument,
    highlightedId: String?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val listState = rememberLazyListState()

    // When a citation is tapped, scroll to that paragraph (+1 because item 0 is the title)
    LaunchedEffect(highlightedId) {
        val index = document.paragraphs.indexOfFirst { it.id == highlightedId }
        if (index >= 0) listState.animateScrollToItem(index + 1)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 16.dp,
            bottom = 16.dp + contentPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                if (onBack != null) TextButton(onClick = onBack) { Text("← Back to chat") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        document.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    if (onClose != null) TextButton(onClick = onClose) { Text("Close") }
                }
            }
        }
        items(document.paragraphs, key = { it.id }) { p ->
            val highlighted = p.id == highlightedId
            Text(
                text = "§${p.id}  ${p.text}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (highlighted) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .padding(8.dp),
            )
        }
    }
}