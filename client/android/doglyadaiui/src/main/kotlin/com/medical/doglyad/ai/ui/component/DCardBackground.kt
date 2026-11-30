package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DCardBackground(
    cornerRadius: Dp,
    color: Color = Color.Transparent,
    gradient: Brush? = null,
    material: DMaterial? = null,
    borderColor: Color = Color.Transparent,
    lineWidth: Dp = 0.dp,
    dash: List<Dp> = emptyList(),
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val background =
        if (material == null) modifier
        else
            modifier.dMaterial(
                material,
                RoundedCornerShape(
                    cornerRadius,
                ),
            )
    Canvas(
        background.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
    ) {
        val corner =
            androidx.compose.ui.geometry.CornerRadius(
                cornerRadius.toPx(),
            )
        if (gradient != null)
            drawRoundRect(
                gradient,
                cornerRadius = corner,
            )
        else
            drawRoundRect(
                color,
                cornerRadius = corner,
            )
        if (lineWidth > 0.dp) {
            val width = lineWidth.toPx()
            drawRoundRect(
                borderColor,
                topLeft =
                    androidx.compose.ui.geometry.Offset(
                        width / 2,
                        width / 2,
                    ),
                size =
                    androidx.compose.ui.geometry.Size(
                        (size.width - width).coerceAtLeast(
                            0f,
                        ),
                        (size.height - width).coerceAtLeast(
                            0f,
                        ),
                    ),
                cornerRadius =
                    androidx.compose.ui.geometry
                        .CornerRadius(
                            (corner.x - width / 2)
                                .coerceAtLeast(
                                    0f,
                                ),
                        ),
                style =
                    Stroke(
                        width,
                        cap = StrokeCap.Round,
                        pathEffect =
                            if (dash.isEmpty()) null
                            else
                                PathEffect.dashPathEffect(
                                    dash
                                        .map { it.toPx() }
                                        .toFloatArray(),
                                ),
                    ),
            )
        }
    }
}
