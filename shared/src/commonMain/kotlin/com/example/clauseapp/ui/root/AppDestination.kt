package com.example.clauseapp.ui.root

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.clauseapp.ui.icons.AppIcons

enum class AppTabs(val label: String) {
    CHAT("Chat"),
    DOCUMENTS("Documents");

    val icon: ImageVector
        get() = when (this) {
            CHAT -> AppIcons.Chat
            DOCUMENTS -> AppIcons.Document
        }
}
