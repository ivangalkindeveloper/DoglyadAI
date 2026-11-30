package com.medical.doglyad.ai.ui

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DAnimatedVisibility(
    isVisible: Boolean,
    animation: DAnimation?,
    transition: DTransition = DTransition.opacity,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        isVisible,
        modifier,
        transition.enter(
            animation,
        ),
        transition.exit(
            animation,
        ),
        content = { content() },
    )
}
