package com.example.clauseapp.ui.documents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clauseapp.models.LegalDocument

@Composable
fun DocumentsScreen(
    documents: List<LegalDocument>,
    onOpen: (LegalDocument) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier, contentPadding = PaddingValues(16.dp)) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Documents",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

        }
        items(documents, key = { it.id }) { doc ->
            Surface(modifier = Modifier.fillMaxWidth().clickable() { onOpen(doc) }) {
                Text(text = doc.title)
                Text(text = doc.paragraphs.count().toString())
            }
        }
    }
}