package com.example.clauseapp.ui.root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.exampe.clauseapp.models.ChatMessage
import com.example.clauseapp.ui.documents.DocumentsScreen
import com.example.clauseapp.ui.documents.DocumentsViewModel
import com.example.clauseapp.ui.workspace.DocumentState
import com.example.clauseapp.ui.workspace.WorkspaceScreen
import com.example.clauseapp.ui.workspace.WorkspaceViewModel
import com.example.clauseapp.ui.workspace.selectedId

data class TabContentParams(
    val currentTab: AppTabs,
    val documentState: DocumentState,
    val messages: List<ChatMessage>,
    val onOpenDocument: (Int) -> Unit,
    val onCloseDocument: () -> Unit,
    val onRetryDocument: () -> Unit,
    val onPickDocument: () -> Unit,
    val onSend: (String) -> Unit,
    val onStop: () -> Unit,
    val contentPadding: PaddingValues,
)

@Composable
fun RootScreen() {
    var current by rememberSaveable { mutableStateOf(AppTabs.CHAT) }
    val workspaceViewModel = viewModel { WorkspaceViewModel() }
    val documentState by workspaceViewModel.documentState.collectAsState()
    val messages by workspaceViewModel.messages.collectAsState()

    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }
    val density = LocalDensity.current
    var navBarHeight by remember { mutableStateOf(0.dp) }
    val tabStateHolder = rememberSaveableStateHolder()

    val safeArea = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val safeTop = safeArea.asPaddingValues().calculateTopPadding()
    val safeBottom = safeArea.asPaddingValues().calculateBottomPadding()

    val keyboard = WindowInsets.ime
    val keyboardOpen by remember(keyboard, density) {
        derivedStateOf { keyboard.getBottom(density) > 0 }
    }
    val focusManager = LocalFocusManager.current

    BoxWithConstraints(
        Modifier.fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .windowInsetsPadding(safeArea.only(WindowInsetsSides.Horizontal))
    ) {
        val useSidebar = maxWidth >= 840.dp

        val tabContentParams = TabContentParams(
            currentTab = current,
            documentState = documentState,
            onOpenDocument = { id -> workspaceViewModel.open(id); current = AppTabs.CHAT },
            onCloseDocument = workspaceViewModel::close,
            onRetryDocument = workspaceViewModel::retry,
            messages = messages,
            onSend = workspaceViewModel::send,
            onStop = workspaceViewModel::stopAnswer,
            onPickDocument = { current = AppTabs.DOCUMENTS },
            contentPadding = PaddingValues(
                top = safeTop,
                bottom = if (useSidebar) safeBottom else navBarHeight,
            )
        )
        if (useSidebar) {
            Row(Modifier.fillMaxSize()) {
                SideNavBar(
                    current = current,
                    onSelect = { current = it },
                    expanded = sidebarExpanded,
                    onToggle = { sidebarExpanded = !sidebarExpanded },
                    contentPadding = PaddingValues(top = safeTop, bottom = safeBottom),
                )
                VerticalDivider()
                tabStateHolder.SaveableStateProvider(key = current.name) {
                    TabContent(tabContentParams, modifier = Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            tabStateHolder.SaveableStateProvider(key = current.name) {
                TabContent(tabContentParams, modifier = Modifier.fillMaxSize())
            }
            AnimatedVisibility(
                visible = !keyboardOpen,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                FloatingNavBar(
                    current = current,
                    onSelect = { current = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .onSizeChanged { size ->
                            navBarHeight = with(density) { size.height.toDp() }
                        }
                        .padding(10.dp)
                        .padding(top = 4.dp, bottom = if (safeBottom > 0.dp) safeBottom else 10.dp),
                )
            }
        }
    }
}

@Composable
private fun TabContent(params: TabContentParams, modifier: Modifier) {
    when (params.currentTab) {
        AppTabs.CHAT -> {
            WorkspaceScreen(
                documentState = params.documentState,
                onRetryDocument = params.onRetryDocument,
                onCloseDocument = params.onCloseDocument,
                onPickDocument = params.onPickDocument,
                contentPadding = params.contentPadding,
                onSend = params.onSend,
                onStop = params.onStop,
                messages = params.messages,
                modifier = modifier,
            )
        }

        AppTabs.DOCUMENTS -> {
            val documentsViewModel = viewModel { DocumentsViewModel() }
            val state by documentsViewModel.uiState.collectAsState()
            DocumentsScreen(
                state = state,
                selectedDocId = params.documentState.selectedId,
                onOpen = params.onOpenDocument,
                onRetry = documentsViewModel::load,
                contentPadding = params.contentPadding,
                modifier = modifier,
            )
        }
    }
}