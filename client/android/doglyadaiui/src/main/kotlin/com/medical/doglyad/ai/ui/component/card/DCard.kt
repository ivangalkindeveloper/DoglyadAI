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
fun DCard(
    action: () -> Unit,
    content: @Composable () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
    isSelected: Boolean? = null,
) {
    val theme = DTheme.current
    Box(
        Modifier.fillMaxWidth()
            .heightIn(
                min = theme.size.s48,
            )
            .clip(
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .background(
                theme.color.grayscaleBackground,
            )
            .clickable(
                enabled = !isDisabled,
                role = Role.Button,
                onClick = action,
            )
            .padding(
                theme.size.s14,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
                isSelected,
            ),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides
                if (isDisabled) theme.color.grayscalePlacehold
                else theme.color.grayscaleHeader,
        ) {
            content()
        }
    }
}
