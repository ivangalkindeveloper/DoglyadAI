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
fun DCloseButton(
    style: DCloseButtonStyle = DCloseButtonStyle.regular,
    action: () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    DTextButton(
        action,
        content = {
            when (style) {
                DCloseButtonStyle.regular ->
                    DIcon(
                        R.drawable.close_circle,
                        theme.color.grayscaleLine,
                        22.dp,
                    )
                DCloseButtonStyle.destructive ->
                    Box(
                        Modifier.size(
                                theme.size.s24,
                            )
                            .background(
                                theme.color
                                    .dangerDefaultWeak,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        DIcon(
                            R.drawable.close,
                            theme.color.dangerDefault,
                            theme.size.s16,
                        )
                    }
            }
        },
        isDisabled,
        accessibilityElement,
        accessibilityIdentifier,
    )
}
