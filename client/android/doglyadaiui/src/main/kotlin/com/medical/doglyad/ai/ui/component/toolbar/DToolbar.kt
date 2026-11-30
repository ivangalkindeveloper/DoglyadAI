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
fun DToolbar(
    onTapUp: (() -> Unit)? = null,
    onTapDown: (() -> Unit)? = null,
    onTapDone: () -> Unit,
    trailButtons: List<@Composable () -> Unit> = emptyList(),
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Row(
        Modifier.fillMaxWidth()
            .heightIn(
                min = theme.size.s48,
            )
            .padding(
                horizontal = theme.size.s8,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onTapUp != null)
            DToolbarButton(
                DToolbarButton.Style.grayscaleHeader,
                content =
                    DToolbarButton.Content.Icon(
                        R.drawable.up,
                    ),
                action = onTapUp,
                isDisabled = isDisabled,
                accessibilityIdentifier = "keyboard.previous",
            )
        if (onTapDown != null)
            DToolbarButton(
                DToolbarButton.Style.grayscaleHeader,
                content =
                    DToolbarButton.Content.Icon(
                        R.drawable.down,
                    ),
                action = onTapDown,
                isDisabled = isDisabled,
                accessibilityIdentifier = "keyboard.next",
            )
        Spacer(
            Modifier.weight(
                1f,
            ),
        )
        DToolbarButton(
            DToolbarButton.Style.grayscaleHeader,
            content =
                DToolbarButton.Content.Icon(
                    R.drawable.check,
                ),
            action = onTapDone,
            isDisabled = isDisabled,
            accessibilityIdentifier = "keyboard.done",
        )
        androidx.compose.runtime.CompositionLocalProvider(
            LocalDToolbarDisabled provides isDisabled,
        ) {
            trailButtons.forEach { it() }
        }
    }
}

internal val LocalDToolbarDisabled = compositionLocalOf { false }
