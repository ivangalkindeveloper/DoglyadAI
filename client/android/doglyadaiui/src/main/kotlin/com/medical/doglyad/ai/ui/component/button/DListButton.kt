package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DListButton(
    @DrawableRes icon: Int,
    title: String,
    action: (() -> Unit)? = null,
    shareItem: String? = null,
    isLoading: Boolean = false,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    require(
        (action != null) != (shareItem != null),
    ) {
        "Provide one list-button action or share item"
    }
    val context = LocalContext.current
    val theme = DTheme.current
    val foreground = if (isDisabled) theme.color.grayscalePlacehold else theme.color.grayscaleHeader
    DCard(
        action = action@{
                if (isLoading) return@action
                if (action != null) action()
                else {
                    context.startActivity(
                        android.content.Intent.createChooser(
                            android.content
                                .Intent(
                                    android.content.Intent
                                        .ACTION_SEND,
                                )
                                .apply {
                                    type = "text/plain"
                                    putExtra(
                                        android.content.Intent
                                            .EXTRA_TEXT,
                                        shareItem,
                                    )
                                },
                            null,
                        ),
                    )
                }
            },
        content = {
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                DIcon(
                    icon,
                    foreground,
                )
                DText(
                    title,
                    theme.typography.linkSmall,
                    foreground,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                    modifier =
                        Modifier.weight(
                            1f,
                        ),
                )
                if (isLoading)
                    CircularProgressIndicator(
                        Modifier.size(
                            theme.size.s20,
                        ),
                        color = foreground,
                        strokeWidth = theme.size.s2,
                    )
            }
        },
        isDisabled = isDisabled,
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
