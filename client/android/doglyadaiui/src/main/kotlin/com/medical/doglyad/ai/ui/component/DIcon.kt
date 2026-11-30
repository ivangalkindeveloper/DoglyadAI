package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DIcon(
    @DrawableRes resource: Int,
    color: Color? = null,
    height: Dp? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Image(
        painterResource(
            resource,
        ),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter =
            ColorFilter.tint(
                color ?: DTheme.current.color.grayscaleHeader,
            ),
        modifier =
            Modifier.size(
                    height ?: DTheme.current.size.s20,
                )
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
    )
}
