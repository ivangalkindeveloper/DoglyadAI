package com.medical.doglyad.ai.ui

import androidx.compose.runtime.*
import dev.chrisbanes.haze.HazeState

@Composable
fun DMaterialScope(
    content: @Composable () -> Unit,
) {
    val state = remember { HazeState() }
    CompositionLocalProvider(
        LocalDMaterialState provides state,
        content = content,
    )
}
