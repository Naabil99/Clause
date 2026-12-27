package com.example.clauseapp.ui.root

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.VerticalDivider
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
import com.example.clauseapp.models.LegalDocument
import com.example.clauseapp.ui.documents.DocumentsScreen
import com.example.clauseapp.ui.workspace.WorkspaceScreen

data class TabContentParams(
    val currentTab: AppTabs,
    val selectedDoc: LegalDocument?,
    val selectedDocId: Int?,
    val onOpenDocument: (LegalDocument) -> Unit,
    val onCloseDocument: () -> Unit,
    val onPickDocument: () -> Unit,
    val contentPadding: PaddingValues,
)

@Composable
fun RootScreen() {
    var current by rememberSaveable { mutableStateOf(AppTabs.CHAT) }
    var selectedDocId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedDoc = SampleData.documents.find { it.id == selectedDocId }

    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }

    val density = LocalDensity.current
    var navBarHeight by remember { mutableStateOf(0.dp) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val useSidebar = maxWidth >= 840.dp

        val tabContentParams = TabContentParams(
            currentTab = current,
            selectedDoc = selectedDoc,
            selectedDocId = selectedDocId,
            onOpenDocument = { doc -> selectedDocId = doc.id; current = AppTabs.CHAT },
            onCloseDocument = { selectedDocId = null },
            onPickDocument = { current = AppTabs.DOCUMENTS },
            contentPadding = if (useSidebar) PaddingValues() else PaddingValues(bottom = navBarHeight)
        )
        if (useSidebar) {
            Row(Modifier.fillMaxSize()) {
                SideNavBar(
                    current = current,
                    onSelect = { current = it },
                    expanded = sidebarExpanded,
                    onToggle = { sidebarExpanded = !sidebarExpanded },
                )
                VerticalDivider()
                TabContent(tabContentParams, modifier = Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            TabContent(tabContentParams, modifier = Modifier.fillMaxSize())
            // 2. The bar, floating on top. It's drawn last, so it sits above the content
            FloatingNavBar(
                current = current,
                onSelect = { current = it },
                modifier = Modifier.align(Alignment.BottomCenter)
                    .onSizeChanged { size -> navBarHeight = with(density) { size.height.toDp() } }
                    .padding(10.dp),
            )
        }
    }
}

@Composable
private fun TabContent(params: TabContentParams, modifier: Modifier) {
    when (params.currentTab) {
        AppTabs.CHAT -> WorkspaceScreen(
            document = params.selectedDoc,
            onCloseDocument = params.onCloseDocument,
            onPickDocument = params.onPickDocument,
            contentPadding = params.contentPadding,
            modifier = modifier,
        )

        AppTabs.DOCUMENTS -> DocumentsScreen(
            documents = SampleData.documents,
            selectedDocId = params.selectedDocId,
            onOpen = params.onOpenDocument,
            contentPadding = params.contentPadding,
            modifier = modifier,
        )
    }
}