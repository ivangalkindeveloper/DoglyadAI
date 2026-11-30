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
fun DBadgeDataView(
    badge: DBadgeData,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    DText(
        badge.title,
        font = theme.typography.linkXSmall,
        color = theme.color.grayscaleBackground,
        maxLines = 1,
        modifier =
            Modifier.background(
                    theme.color.gradientPrimary,
                    CircleShape,
                )
                .padding(
                    horizontal = theme.size.s8,
                    vertical = theme.size.s2,
                )
                .dShimmer(
                    badge.isShimmering,
                )
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
    )
}
