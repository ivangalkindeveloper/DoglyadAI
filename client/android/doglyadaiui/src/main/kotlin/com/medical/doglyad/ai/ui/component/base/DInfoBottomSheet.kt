package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
fun DInfoBottomSheet(
    fraction: Double = .3,
    title: String,
    @DrawableRes image: Int,
    description: String,
    content: (@Composable () -> Unit)? = null,
    buttonTitle: String,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
    buttonAccessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    DBottomSheet(
        title = title,
        fraction = fraction,
        onDismiss = onDismiss,
        content = { toolbarHeight, bottomHeight ->
            Column(
                Modifier.fillMaxSize()
                    .padding(
                        top = toolbarHeight + theme.size.s24,
                        bottom =
                            bottomHeight + theme.size.s24,
                        start = theme.size.s16,
                        end = theme.size.s16,
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s24,
                        Alignment.CenterVertically,
                    ),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
            ) {
                DAssetScaleImage(
                    image,
                    DAssetImageWidthScale.compact,
                )
                DText(
                    description,
                    font = theme.typography.textSmall,
                    color = theme.color.grayscalePlacehold,
                    alignment = TextAlign.Center,
                )
                if (content != null) content()
            }
        },
        bottom = {
            Box(
                Modifier.padding(
                    horizontal = theme.size.s16,
                ),
            ) {
                DButton(
                    title = buttonTitle,
                    action = onTap,
                    isLoading = isLoading,
                    accessibilityIdentifier =
                        buttonAccessibilityIdentifier
                            ?: accessibilityIdentifier?.let {
                                "$it.action"
                            },
                )
            }
        },
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
