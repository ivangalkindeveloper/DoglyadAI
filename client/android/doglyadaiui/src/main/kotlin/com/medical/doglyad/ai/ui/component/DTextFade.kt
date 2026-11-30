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
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DTextFade(
    backgroundColor: Color,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Box(
        Modifier.size(
                width = 100.dp,
                height = 16.dp,
            )
            .background(
                Brush.horizontalGradient(
                    listOf(
                        backgroundColor.copy(
                            alpha = 0f,
                        ),
                        backgroundColor,
                    ),
                ),
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    )
}
