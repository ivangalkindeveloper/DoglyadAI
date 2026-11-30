package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DCaptureFrame(
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Canvas(
        modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
    ) {
        val length = theme.size.s48.toPx()
        val radius = theme.size.s48.toPx()
        val lineWidth = theme.size.s8.toPx() / 2
        val path =
            Path().apply {
                moveTo(
                    0f,
                    length,
                )
                lineTo(
                    0f,
                    radius,
                )
                quadraticTo(
                    0f,
                    0f,
                    radius,
                    0f,
                )
                lineTo(
                    length,
                    0f,
                )
                moveTo(
                    size.width - length,
                    0f,
                )
                lineTo(
                    size.width - radius,
                    0f,
                )
                quadraticTo(
                    size.width,
                    0f,
                    size.width,
                    radius,
                )
                lineTo(
                    size.width,
                    length,
                )
                moveTo(
                    0f,
                    size.height - length,
                )
                lineTo(
                    0f,
                    size.height - radius,
                )
                quadraticTo(
                    0f,
                    size.height,
                    radius,
                    size.height,
                )
                lineTo(
                    length,
                    size.height,
                )
                moveTo(
                    size.width - length,
                    size.height,
                )
                lineTo(
                    size.width - radius,
                    size.height,
                )
                quadraticTo(
                    size.width,
                    size.height,
                    size.width,
                    size.height - radius,
                )
                lineTo(
                    size.width,
                    size.height - length,
                )
            }
        drawPath(
            path,
            theme.color.grayscaleBackgroundWeak,
            style =
                Stroke(
                    lineWidth,
                ),
        )
    }
}
