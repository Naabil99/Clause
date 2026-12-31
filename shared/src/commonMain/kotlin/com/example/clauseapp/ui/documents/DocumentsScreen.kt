package com.example.clauseapp.ui.documents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.exampe.clauseapp.models.DocumentSummary
import com.example.clauseapp.ui.common.LoadState
import com.example.clauseapp.ui.common.StatusBarFade
import com.example.clauseapp.ui.icons.AppIcons

private val MaxContentWidth = 720.dp // stops cards stretching on wide screens

@Composable
fun DocumentsScreen(
    state: LoadState<List<DocumentSummary>>,
    selectedDocId: Int?,
    onRetry: () -> Unit,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    when (state) {
        LoadState.Loading -> LoadingView(modifier, contentPadding)

        is LoadState.Error -> ErrorView(
            message = state.message,
            onRetry = onRetry,
            modifier = modifier,
            contentPadding = contentPadding,
        )

        is LoadState.Success -> DocumentsList(
            documents = state.data,
            selectedDocId = selectedDocId,
            onOpen = onOpen,
            modifier = modifier,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun DocumentsList(
    documents: List<DocumentSummary>,
    selectedDocId: Int?,
    onOpen: (Int) -> Unit,
    modifier: Modifier,
    contentPadding: PaddingValues,
) {
    Box(modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 24.dp + contentPadding.calculateTopPadding(),
                bottom = 16.dp + contentPadding.calculateBottomPadding(),
            ),
        ) {
            item { Header(count = documents.size) }

            if (documents.isEmpty()) {
                item {
                    Text(
                        "No documents yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val documentsByMonth = documents.groupBy { it.date.year to it.date.month }
            documentsByMonth.forEach { (yearMonth, docsInMonth) ->
                val [year, month] = yearMonth
                item(key = "header-$year-${month.ordinal}") {
                    MonthHeader("${monthNames[month.ordinal]} $year")
                }
                items(docsInMonth, key = { it.id }) { doc ->
                    DocumentCard(
                        document = doc,
                        isOpen = doc.id == selectedDocId,
                        onClick = { onOpen(doc.id) },
                    )
                }
            }
        }
        StatusBarFade(contentPadding.calculateTopPadding())
    }
}

@Composable
private fun MonthHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = MaxContentWidth)
            .padding(top = 12.dp),
    )
}

private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

@Composable
private fun Header(count: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .widthIn(max = MaxContentWidth)
            .padding(bottom = 8.dp)
    ) {
        Text("Documents", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "$count documents · tap one to open it in the chat",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DocumentCard(
    document: DocumentSummary,
    isOpen: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().widthIn(max = MaxContentWidth),
        colors = CardDefaults.cardColors(
            containerColor =
                if (isOpen) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Document,
                    contentDescription = null, // the title next to it says what it is
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(Modifier.width(16.dp))

            // weight(1f) = "take the remaining space", pushes the badge to the right
            Column(Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${document.date.day} ${
                        monthNames[document.date.month.ordinal].take(
                            3
                        )
                    } · ${document.paragraphCount} paragraphs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (isOpen) {
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun LoadingView(modifier: Modifier, contentPadding: PaddingValues) {
    Column(
        modifier = modifier.fillMaxSize().padding(contentPadding).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Loading documents…", style = MaterialTheme.typography.titleMedium)
        Text(
            "The first load can take up to a minute while the free server wakes up.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(contentPadding).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Couldn't load documents", style = MaterialTheme.typography.titleMedium)
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}