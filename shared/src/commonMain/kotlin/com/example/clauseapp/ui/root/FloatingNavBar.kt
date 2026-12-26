package com.example.clauseapp.ui.root

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.clauseapp.ui.icons.AppIcons


@Composable
fun FloatingNavBar(
    current: AppTabs,
    onSelect: (AppTabs) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),   // pill shape
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,           // the "hovering" shadow
    ) {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTabs.entries.forEach { dest ->
                if (dest === current) {
                    FilledTonalButton(
                        onClick = { onSelect(dest) },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = buttonColors(true)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val label = tabLabel(dest)
                            Icon(
                                imageVector = tabIcon(dest),
                                contentDescription = label,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(text = label, maxLines = 1, softWrap = false)
                        }
                    }
                } else {
                    FilledTonalButton(
                        onClick = { onSelect(dest) },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = buttonColors()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val label = tabLabel(dest)
                            Icon(
                                imageVector = tabIcon(dest),
                                contentDescription = label,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(text = label, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(selectedTab: AppTabs): ImageVector {
    return when (selectedTab) {
        AppTabs.DOCUMENTS -> AppIcons.Document
        AppTabs.CHAT -> AppIcons.Chat
    }
}

private fun tabLabel(selectedTab: AppTabs): String {
    return when (selectedTab) {
        AppTabs.DOCUMENTS -> "Documents"
        AppTabs.CHAT -> "Chat"
    }
}

@Composable
private fun buttonColors(isActiveTab: Boolean = false): ButtonColors {
    if (isActiveTab) {
        return ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
    return ButtonDefaults.textButtonColors(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}