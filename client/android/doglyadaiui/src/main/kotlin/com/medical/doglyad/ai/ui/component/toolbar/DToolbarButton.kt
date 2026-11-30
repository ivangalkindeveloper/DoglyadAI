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
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

object DToolbarButton {
    enum class Style {
        grayscaleHeader,
        primaryDefault,
    }

    sealed class Content private constructor() {
        data class Icon
        constructor(
            @DrawableRes val resource: Int,
        ) : Content()

        data class Text
        constructor(
            val text: String,
        ) : Content()
    }
}

@Composable
fun DToolbarButton(
    style: DToolbarButton.Style,
    badge: DButtonBadgeData? = null,
    content: DToolbarButton.Content,
    action: () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val isUnavailable = isDisabled || LocalDToolbarDisabled.current
    val foreground =
        when (style) {
            DToolbarButton.Style.grayscaleHeader -> theme.color.grayscaleHeader
            DToolbarButton.Style.primaryDefault -> theme.color.grayscaleBackground
        }
    DTextButton(
        action,
        content = {
            Box(
                Modifier.defaultMinSize(
                    theme.size.s48,
                    theme.size.s48,
                ),
                contentAlignment = Alignment.Center,
            ) {
                DBadge(
                    badge?.title.orEmpty(),
                    isVisible = badge?.isVisible == true,
                    isShimmering =
                        badge?.isShimmering == true,
                    content = {
                        Box(
                            Modifier.defaultMinSize(
                                    theme.size.s40,
                                    theme.size.s40,
                                )
                                .then(
                                    when (style) {
                                        DToolbarButton.Style.grayscaleHeader ->
                                            Modifier
                                                .dMaterial(
                                                    DMaterial
                                                        .ultraThinMaterial,
                                                    CircleShape,
                                                )
                                        DToolbarButton.Style.primaryDefault ->
                                            Modifier
                                                .background(
                                                    theme.color
                                                        .gradientPrimaryWeak,
                                                    CircleShape,
                                                )
                                    },
                                ),
                            contentAlignment =
                                Alignment.Center,
                        ) {
                            when (content) {
                                is DToolbarButton.Content.Icon ->
                                    DIcon(
                                        content.resource,
                                        foreground,
                                    )
                                is DToolbarButton.Content.Text ->
                                    DText(
                                        content.text,
                                        theme.typography
                                            .linkSmall,
                                        foreground,
                                        maxLines = 1,
                                        modifier =
                                            Modifier.padding(
                                                horizontal =
                                                    theme.size
                                                        .s12,
                                            ),
                                    )
                            }
                        }
                    },
                )
            }
        },
        isDisabled = isUnavailable,
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
