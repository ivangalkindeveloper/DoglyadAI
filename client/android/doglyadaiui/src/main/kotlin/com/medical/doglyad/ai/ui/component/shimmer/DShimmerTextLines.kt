package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DShimmerTextLines(
    lineHeight: Dp,
    lineWidths: List<Float> =
        listOf(
            .9f,
            .72f,
            .84f,
            .55f,
        ),
    spacing: Dp = 0.dp,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Column(
        Modifier.fillMaxWidth()
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                spacing,
            ),
    ) {
        lineWidths.forEach { fraction ->
            Box(
                Modifier.fillMaxWidth()
                    .height(
                        lineHeight,
                    ),
                contentAlignment = Alignment.CenterStart,
            ) {
                DShimmerPlaceholder(
                    cornerRadius = lineHeight,
                    modifier =
                        Modifier.fillMaxWidth(
                                fraction.coerceIn(
                                    0f,
                                    1f,
                                ),
                            )
                            .height(
                                lineHeight * .7f,
                            ),
                )
            }
        }
    }
}
