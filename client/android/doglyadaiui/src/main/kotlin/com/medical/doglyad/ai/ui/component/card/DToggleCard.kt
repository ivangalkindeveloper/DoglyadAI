package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun DToggleCard(
    title: String,
    description: String? = null,
    value: Boolean,
    action: () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        DAccessibilityChildBehavior.combine,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s4,
            ),
    ) {
        DCard(
            action,
            content = {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    DText(
                        title,
                        font = theme.typography.linkSmall,
                        modifier =
                            Modifier.weight(
                                1f,
                            ),
                    )
                    Spacer(
                        Modifier.width(
                            theme.size.s16,
                        ),
                    )
                    DToggle(
                        title = "",
                        value = value,
                        onCheckedChanged = null,
                        isDisabled = isDisabled,
                    )
                }
            },
            isDisabled,
            accessibilityElement,
            accessibilityIdentifier,
            value,
        )
        if (description != null)
            DText(
                description,
                font = theme.typography.textXSmall,
                color = theme.color.grayscalePlacehold,
                modifier =
                    Modifier.padding(
                        horizontal = theme.size.s8,
                    ),
            )
    }
}
