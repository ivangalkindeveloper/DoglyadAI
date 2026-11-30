package com.medical.doglyad.ai.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.snap

enum class DTransition {
    opacity,
    scale,
    moveTop,
    moveBottom;

    fun enter(
        animation: DAnimation?,
    ): EnterTransition =
        fadeIn(
            animation?.spec() ?: snap(),
        ) +
            when (this) {
                opacity -> EnterTransition.None
                scale ->
                    scaleIn(
                        animation?.spec() ?: snap(),
                        initialScale = 0f,
                    )
                moveTop ->
                    slideInVertically(
                        animation?.spec() ?: snap(),
                    ) {
                        -it
                    }
                moveBottom ->
                    slideInVertically(
                        animation?.spec() ?: snap(),
                    ) {
                        it
                    }
            }

    fun exit(
        animation: DAnimation?,
    ): ExitTransition =
        fadeOut(
            animation?.spec() ?: snap(),
        ) +
            when (this) {
                opacity -> ExitTransition.None
                scale ->
                    scaleOut(
                        animation?.spec() ?: snap(),
                        targetScale = 0f,
                    )
                moveTop ->
                    slideOutVertically(
                        animation?.spec() ?: snap(),
                    ) {
                        -it
                    }
                moveBottom ->
                    slideOutVertically(
                        animation?.spec() ?: snap(),
                    ) {
                        it
                    }
            }
}
