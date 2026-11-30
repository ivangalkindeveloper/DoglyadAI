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
fun DPageIndicator(
    count: Int,
    currentIndex: Int,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Row(
        Modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s4,
            ),
    ) {
        repeat(
            count.coerceAtLeast(
                0,
            ),
        ) { index ->
            Box(
                Modifier.weight(
                        1f,
                    )
                    .height(
                        theme.size.s2,
                    )
                    .background(
                        if (index <= currentIndex) theme.color.primaryDefault
                        else theme.color.grayscaleLine,
                        CircleShape,
                    ),
            )
        }
    }
}
