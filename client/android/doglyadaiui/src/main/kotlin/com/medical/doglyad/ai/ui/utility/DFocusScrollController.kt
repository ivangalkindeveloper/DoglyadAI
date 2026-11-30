package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.ScrollState
import androidx.compose.ui.geometry.Rect

class DFocusScrollController constructor() {
    private val itemPositions = mutableMapOf<Any, Float>()
    private var viewport = Rect.Zero

    internal fun updateViewport(
        bounds: Rect,
    ) {
        viewport = bounds
    }

    internal fun updateItem(
        id: Any,
        top: Float,
        proxy: ScrollState,
    ) {
        itemPositions[id] = top - viewport.top + proxy.value
    }

    internal fun removeItem(
        id: Any,
    ) {
        itemPositions.remove(
            id,
        )
    }

    suspend fun scroll(
        focus: Any?,
        proxy: ScrollState,
        anchor: Float,
        animation: FiniteAnimationSpec<Float>,
    ) {
        val position = itemPositions[focus] ?: return
        proxy.animateScrollTo(
            (position - viewport.height * anchor)
                .toInt()
                .coerceIn(
                    0,
                    proxy.maxValue,
                ),
            animation,
        )
    }
}
