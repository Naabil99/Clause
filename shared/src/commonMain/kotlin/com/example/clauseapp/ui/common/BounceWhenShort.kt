package com.example.clauseapp.ui.common

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds

val LazyListState.canScroll: Boolean
    get() = canScrollForward || canScrollBackward

@Composable
fun Modifier.bounceWhenShort(listState: LazyListState): Modifier {
    val effect = rememberOverscrollEffect()
    return this
        .clipToBounds()
        .overscroll(effect)
        .scrollable(
            state = rememberScrollableState { 0f },   // moves nothing, so it all goes to the bounce
            orientation = Orientation.Vertical,
            overscrollEffect = effect,
            enabled = !listState.canScroll,
        )
}