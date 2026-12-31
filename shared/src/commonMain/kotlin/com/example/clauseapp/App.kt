package com.example.clauseapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.clauseapp.ui.root.RootScreen
import com.example.clauseapp.ui.theme.ClauseTheme

@Composable
@Preview
fun App() {
    ClauseTheme {
        Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
            RootScreen()
        }
    }
}
