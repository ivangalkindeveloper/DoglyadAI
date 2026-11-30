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
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DButton(
    @DrawableRes image: Int? = null,
    title: String? = null,
    truncatingTitleSuffix: String? = null,
    badge: DButtonBadgeData? = null,
    action: () -> Unit,
    isLoading: Boolean = false,
    isDisabled: Boolean = false,
    style: DButtonStyleType = DButtonStyleType.primaryButton,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    DButtonStyle(
            style,
        )
        .makeBody(
            isEnabled = !isDisabled,
            isPressed = isPressed,
            modifier =
                Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = !isDisabled,
                        role = Role.Button,
                    ) {
                        if (!isLoading) action()
                    }
                    .dAccessibility(
                        accessibilityElement,
                        accessibilityIdentifier,
                    ),
        ) { foreground ->
            if (isLoading)
                CircularProgressIndicator(
                    Modifier.size(
                        theme.size.s20,
                    ),
                    color = foreground,
                    strokeWidth = theme.size.s2,
                )
            else if (badge != null)
                DBadge(
                    badge.title,
                    badge.isVisible,
                    badge.isShimmering,
                    content = {
                        DButtonLabelView(
                            image,
                            title,
                            truncatingTitleSuffix,
                            foreground,
                        )
                    },
                )
            else
                DButtonLabelView(
                    image,
                    title,
                    truncatingTitleSuffix,
                    foreground,
                )
        }
}
