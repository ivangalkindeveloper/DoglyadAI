package com.medical.doglyad.ai.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun <S> DAnimatedContent(
    state: S,
    animation: DAnimation?,
    transition: DTransition = DTransition.opacity,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any? = { it },
    content: @Composable (S) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        contentKey = contentKey,
        transitionSpec = {
            (transition.enter(
                    animation,
                ) togetherWith
                    transition.exit(
                        animation,
                    ))
                .using(
                    SizeTransform(
                        clip = false,
                    ) { _, _ ->
                        animation?.spec() ?: snap()
                    },
                )
        },
    ) { snapshot ->
        content(
            snapshot,
        )
    }
}
