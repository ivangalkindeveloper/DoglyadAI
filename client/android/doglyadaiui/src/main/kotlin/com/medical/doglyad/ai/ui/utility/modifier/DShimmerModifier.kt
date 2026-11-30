package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.*

fun Modifier.dShimmer(
    isShimmering: Boolean = true,
    cornerRadius: Dp = Dp.Infinity,
    isContentMasked: Boolean = false,
): Modifier = composed {
    if (!isShimmering) this
    else {
        val layoutDirection = LocalLayoutDirection.current
        val transition =
            rememberInfiniteTransition(
                label = "DShimmer",
            )
        val progress by
            transition.animateFloat(
                0f,
                1f,
                infiniteRepeatable(
                    tween(
                        durationMillis = 1500,
                        delayMillis = 2400,
                        easing = LinearEasing,
                    ),
                    RepeatMode.Restart,
                ),
                label = "DShimmerProgress",
            )

        graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val bandSize = if (isContentMasked) .4f else .8f
                val start = -bandSize + (1 + bandSize) * progress
                val end = (1 + bandSize) * progress
                val isRightToLeft = layoutDirection == LayoutDirection.Rtl
                val brush =
                    Brush.linearGradient(
                        colors =
                            if (isContentMasked)
                                listOf(
                                    Color.White.copy(
                                        alpha = .8f,
                                    ),
                                    Color.White,
                                    Color.White.copy(
                                        alpha = .8f,
                                    ),
                                )
                            else
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(
                                        alpha = .8f,
                                    ),
                                    Color.Transparent,
                                ),
                        start =
                            Offset(
                                (if (isRightToLeft) 1 - start else start) *
                                    size.width,
                                start * size.height,
                            ),
                        end =
                            Offset(
                                (if (isRightToLeft) 1 - end else end) *
                                    size.width,
                                end * size.height,
                            ),
                    )
                if (isContentMasked)
                    drawRect(
                        brush,
                        blendMode = BlendMode.DstIn,
                    )
                else {
                    val radius =
                        cornerRadius
                            .toPx()
                            .coerceIn(
                                0f,
                                size.minDimension / 2,
                            )
                    drawRoundRect(
                        brush,
                        cornerRadius =
                            CornerRadius(
                                radius,
                            ),
                        blendMode = BlendMode.Overlay,
                    )
                }
            }
    }
}
