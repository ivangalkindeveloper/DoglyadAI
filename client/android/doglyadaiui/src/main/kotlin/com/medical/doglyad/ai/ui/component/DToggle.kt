package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DToggle(
    title: String,
    value: Boolean,
    onCheckedChanged: ((Boolean) -> Unit)?,
    isDisabled: Boolean = false,
    visualHeight: Dp? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Row(
        Modifier.then(
                if (title.isEmpty()) Modifier
                else Modifier.fillMaxWidth(),
            )
            .then(
                if (onCheckedChanged == null) Modifier
                else
                    Modifier.toggleable(
                        value,
                        enabled = !isDisabled,
                        role = Role.Switch,
                        onValueChange = onCheckedChanged,
                    ),
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        if (title.isNotEmpty())
            DText(
                title,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
            )
        Box(
            Modifier.then(
                if (visualHeight == null && onCheckedChanged != null)
                    Modifier.minimumInteractiveComponentSize()
                else if (visualHeight == null) Modifier
                else
                    Modifier.size(
                        visualHeight * (52f / 32f),
                        visualHeight,
                    ),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Switch(
                checked = value,
                onCheckedChange = null,
                thumbContent = {
                    Spacer(
                        Modifier.size(
                            theme.size.s16,
                        ),
                    )
                },
                enabled = !isDisabled,
                colors =
                    SwitchDefaults.colors(
                        checkedTrackColor =
                            theme.color.primaryDefault,
                        checkedThumbColor =
                            theme.color.grayscaleBackground,
                        uncheckedTrackColor =
                            theme.color.grayscaleLine,
                        uncheckedThumbColor =
                            theme.color.grayscaleBackground,
                        uncheckedBorderColor =
                            Color.Transparent,
                        disabledCheckedTrackColor =
                            theme.color.primaryDefault.copy(
                                alpha = .35f,
                            ),
                        disabledUncheckedTrackColor =
                            theme.color.grayscaleLine.copy(
                                alpha = .35f,
                            ),
                        disabledCheckedThumbColor =
                            theme.color.grayscaleBackground
                                .copy(
                                    alpha = .7f,
                                ),
                        disabledUncheckedThumbColor =
                            theme.color.grayscaleBackground
                                .copy(
                                    alpha = .7f,
                                ),
                        disabledUncheckedBorderColor =
                            Color.Transparent,
                    ),
                modifier =
                    if (visualHeight == null) Modifier
                    else
                        Modifier.requiredSize(
                                52.dp,
                                32.dp,
                            )
                            .scale(
                                visualHeight / 32.dp,
                            ),
            )
        }
    }
}
