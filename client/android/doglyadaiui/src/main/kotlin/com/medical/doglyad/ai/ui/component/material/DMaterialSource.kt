package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.hazeSource

@Composable
fun DMaterialSource(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = LocalDMaterialState.current
    Box(
        if (state == null) modifier
        else
            modifier.hazeSource(
                state,
            ),
        content = { content() },
    )
}
