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
fun DProgress(
    value: Double,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    LinearProgressIndicator(
        progress = {
            value
                .coerceIn(
                    0.0,
                    1.0,
                )
                .toFloat()
        },
        modifier =
            Modifier.fillMaxWidth()
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
        color = DTheme.current.color.primaryDefault,
    )
}
