package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

@Stable
internal class DStretchyHeaderState constructor() : NestedScrollConnection {
    var headerCount by
        mutableIntStateOf(
            0,
        )
    var stretch by
        mutableFloatStateOf(
            0f,
        )
        private set

    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (
            headerCount == 0 ||
                stretch <= 0 ||
                available.y >= 0 ||
                source != NestedScrollSource.UserInput
        )
            return Offset.Zero
        val consumed =
            maxOf(
                available.y,
                -stretch * 2,
            )
        stretch =
            maxOf(
                0f,
                stretch + consumed / 2,
            )
        return Offset(
            0f,
            consumed,
        )
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (headerCount == 0 || available.y <= 0 || source != NestedScrollSource.UserInput)
            return Offset.Zero
        stretch += available.y / 2
        return Offset(
            0f,
            available.y,
        )
    }

    override suspend fun onPreFling(
        available: Velocity,
    ): Velocity {
        if (stretch <= 0) return Velocity.Zero
        AnimationState(
                stretch,
            )
            .animateTo(
                0f,
                spring(
                    dampingRatio = 1f,
                ),
            ) {
                stretch =
                    value.coerceAtLeast(
                        0f,
                    )
            }
        return Velocity(
            0f,
            available.y,
        )
    }
}

internal val LocalDStretchyHeaderState = staticCompositionLocalOf<DStretchyHeaderState?> { null }
