package com.medical.doglyad.ai.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalDPreviewFocusedField = staticCompositionLocalOf<Any?> { null }

@Composable
fun DPreviewFocusModifier(
    value: Any,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDPreviewFocusedField provides value,
        content = content,
    )
}
