package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*

@Composable
fun DStretchyHeader(
    height: Dp,
    content: @Composable () -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val state = LocalDStretchyHeaderState.current
    DisposableEffect(
        state,
    ) {
        state?.let { it.headerCount++ }
        onDispose { state?.let { it.headerCount-- } }
    }
    val stretch =
        with(
            LocalDensity.current,
        ) {
            (state?.stretch ?: 0f).toDp()
        }
    Box(
        Modifier.fillMaxWidth()
            .height(
                height,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    ) {
        Box(
            Modifier.fillMaxWidth()
                .wrapContentHeight(
                    Alignment.Top,
                    unbounded = true,
                )
                .requiredHeight(
                    height + stretch,
                )
                .offset(
                    y = -stretch,
                )
                .clipToBounds(),
        ) {
            content()
        }
    }
}
