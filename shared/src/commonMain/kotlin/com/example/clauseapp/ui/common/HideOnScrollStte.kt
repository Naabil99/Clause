package com.example.clauseapp.ui.common

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

@Stable
class HideOnScrollState {
    var barHeight by mutableIntStateOf(0)       // measured by the bar, in pixels
    var offset by mutableFloatStateOf(0f)       // 0 = visible, -barHeight = hidden
        private set

    val connection = object : NestedScrollConnection {
        // After the list moves: move the bar the same distance
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            offset = (offset + consumed.y).coerceIn(-barHeight.toFloat(), 0f)
            return Offset.Zero
        }

        // When the movement ends: never leave it half hidden
        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val target = if (offset < -barHeight / 2f) -barHeight.toFloat() else 0f
            animate(initialValue = offset, targetValue = target) { value, _ -> offset = value }
            return Velocity.Zero
        }
    }
}