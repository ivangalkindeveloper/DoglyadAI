package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.*

@Stable
class DTheme
constructor(
    color: DColor,
    val size: DSize,
    val typography: DTypography,
) {
    var color by
        mutableStateOf(
            color,
        )
        private set

    val animation: FiniteAnimationSpec<Float> =
        spring(
            dampingRatio = 0.75f,
        )

    fun changeColor(
        color: DColor,
    ) {
        this.color = color
    }

    companion object {
        val current: DTheme
            @Composable get() = LocalDTheme.current
    }
}

internal val LocalDTheme =
    staticCompositionLocalOf<DTheme> {
        error(
            "DThemeWrapperModifier must provide the DoglyadAI theme",
        )
    }
