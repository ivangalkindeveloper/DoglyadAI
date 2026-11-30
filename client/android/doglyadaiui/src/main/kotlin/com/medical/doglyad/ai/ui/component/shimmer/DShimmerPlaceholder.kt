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
fun DShimmerPlaceholder(
    cornerRadius: Dp? = null,
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Box(
        modifier
            .clip(
                RoundedCornerShape(
                    cornerRadius
                        ?: theme.size.cardCornerRadius,
                ),
            )
            .background(
                theme.color.grayscaleLine.copy(
                    alpha = .5f,
                ),
            )
            .dShimmer(
                cornerRadius =
                    cornerRadius
                        ?: theme.size.cardCornerRadius,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    )
}
