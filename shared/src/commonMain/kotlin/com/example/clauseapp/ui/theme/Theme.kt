package com.example.clauseapp.ui.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark-only palette: deep blue-grey surfaces, soft blue accent, warm gold
// for highlights (cited paragraphs), like a highlighter on paper.
private val ClauseDarkColors = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF0B1B3A),
    primaryContainer = Color(0xFF1E3A6B),
    onPrimaryContainer = Color(0xFFD8E4FF),

    secondary = Color(0xFFB7C4E0),
    onSecondary = Color(0xFF1C2638),
    secondaryContainer = Color(0xFF2A3347),
    onSecondaryContainer = Color(0xFFDCE3F5),

    tertiary = Color(0xFFE5C07B),
    onTertiary = Color(0xFF3A2A00),
    tertiaryContainer = Color(0xFF4A3B12),
    onTertiaryContainer = Color(0xFFFFE6A8),

    background = Color(0xFF0E1116),
    onBackground = Color(0xFFE3E6EC),
    surface = Color(0xFF0E1116),
    onSurface = Color(0xFFE3E6EC),
    surfaceVariant = Color(0xFF1F242D),
    onSurfaceVariant = Color(0xFF9AA3B2),

    surfaceContainerLowest = Color(0xFF0A0C10),
    surfaceContainerLow = Color(0xFF151920),
    surfaceContainer = Color(0xFF1A1F27),
    surfaceContainerHigh = Color(0xFF222832),
    surfaceContainerHighest = Color(0xFF2B323D),

    outline = Color(0xFF3A4250),
    outlineVariant = Color(0xFF2A303A),
)

@Composable
fun ClauseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ClauseDarkColors, content = content)
}