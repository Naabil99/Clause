package com.example.clauseapp.ui.root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.clauseapp.ui.icons.AppIcons

// Used instead of the bottom bar on wide screens (large tablets, desktop)
@Composable
fun SideNavBar(
    current: AppTabs,
    onSelect: (AppTabs) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    val width by animateDpAsState(
        targetValue = if (expanded) 200.dp else 72.dp,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
    )
    Surface(
        modifier = modifier.fillMaxHeight().width(width),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding).padding(12.dp).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.semantics {
                    contentDescription = if (expanded) "Collapse sidebar" else "Expand sidebar"
                },
            ) {
                Icon(
                    imageVector = AppIcons.MenuIcon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(8.dp))

            AppTabs.entries.forEach { tab ->
                SideNavItem(
                    tab = tab,
                    selected = tab == current,
                    expanded = expanded,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun SideNavItem(
    tab: AppTabs,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = navItemContentColor(selected)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                MaterialTheme.colorScheme.secondaryContainer.copy(
                    alpha = navItemContainerColor(
                        selected
                    )
                )
            )
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = tab.icon,
            // When collapsed there's no visible text, so the icon must describe itself
            contentDescription = if (expanded) null else tab.label,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        AnimatedVisibility(visible = expanded) {
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                softWrap = false, // no wrapping while the width animates
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}