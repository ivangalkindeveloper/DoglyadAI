package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

data class DAnimation
constructor(
    private val durationMillis: Int,
    private val easing: Easing,
) {
    fun <T> spec(): FiniteAnimationSpec<T> =
        tween(
            durationMillis,
            easing = easing,
        )

    companion object {
        val default =
            DAnimation(
                350,
                CubicBezierEasing(
                    .42f,
                    0f,
                    .58f,
                    1f,
                ),
            )
    }
}
