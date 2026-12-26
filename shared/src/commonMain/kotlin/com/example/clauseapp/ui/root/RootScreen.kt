package com.example.clauseapp.ui.root

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.clauseapp.data.SampleData
import com.example.clauseapp.ui.documents.DocumentsScreen
import com.example.clauseapp.ui.workspace.WorkspaceScreen

@Composable
fun RootScreen() {
    var current by rememberSaveable { mutableStateOf(AppTabs.CHAT) }
    var selectedDocId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedDoc = SampleData.documents.find { it.id == selectedDocId }

    val density = LocalDensity.current
    var navBarHeight by remember { mutableStateOf(0.dp) }
    val navBarPadding = PaddingValues(bottom = navBarHeight)

    Box(Modifier.fillMaxSize()) {
        when (current) {
            AppTabs.CHAT -> WorkspaceScreen(
                document = selectedDoc,
                onCloseDocument = { selectedDocId = null },
                onPickDocument = { current = AppTabs.DOCUMENTS },
                contentPadding = navBarPadding,
                modifier = Modifier.fillMaxSize(),
            )

            AppTabs.DOCUMENTS -> DocumentsScreen(
                documents = SampleData.documents,
                selectedDocId = selectedDocId,
                onOpen = { doc ->
                    selectedDocId = doc.id                // select it...
                    current = AppTabs.CHAT         // ...and jump to the chat
                },
                contentPadding = navBarPadding,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 2. The bar, floating on top. It's drawn last, so it sits above the content
        FloatingNavBar(
            current = current,
            onSelect = { current = it },
            modifier = Modifier.align(Alignment.BottomCenter)
                .onSizeChanged { size -> navBarHeight = with(density) { size.height.toDp() } }
                .padding(16.dp),
        )
    }
}