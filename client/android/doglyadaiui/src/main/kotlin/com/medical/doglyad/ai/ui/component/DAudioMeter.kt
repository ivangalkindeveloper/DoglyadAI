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
fun DAudioMeter(
    level: Float,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val normalizedLevel by
        animateFloatAsState(
            level.coerceIn(
                0f,
                1f,
            ),
            theme.animation,
        )
    Row(
        Modifier.height(
                theme.size.s24,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s4,
            ),
    ) {
        listOf(
                .3f,
                .55f,
                .8f,
                1f,
                .7f,
                .85f,
                1f,
                .75f,
                .5f,
                .3f,
            )
            .forEach { weight ->
                Box(
                    Modifier.width(
                            theme.size.s4,
                        )
                        .height(
                            theme.size.s4 +
                                (theme.size.s24 - theme.size.s4) *
                                    weight *
                                    normalizedLevel,
                        )
                        .background(
                            theme.color
                                .grayscaleBackgroundWeak,
                            CircleShape,
                        ),
                )
            }
    }
}
