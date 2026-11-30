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
fun DTextButton(
    action: () -> Unit,
    content: @Composable () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
    isSelected: Boolean? = null,
) {
    Box(
        Modifier.clickable(
                enabled = !isDisabled,
                role = Role.Button,
                onClick = action,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
                isSelected,
            ),
    ) {
        content()
    }
}
