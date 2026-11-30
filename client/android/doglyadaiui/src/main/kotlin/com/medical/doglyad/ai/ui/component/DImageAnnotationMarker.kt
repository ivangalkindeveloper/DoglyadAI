package com.medical.doglyad.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints

@Composable
fun DImageAnnotationMarker(
    title: String,
    onTap: () -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    DTextButton(
        onTap,
        content = {
            Layout(
                content = {
                    Box(
                        Modifier.size(
                                theme.size.s12,
                            )
                            .background(
                                theme.color.primaryDefault,
                                CircleShape,
                            )
                            .border(
                                theme.size.s1,
                                theme.color
                                    .grayscaleBackground,
                                CircleShape,
                            ),
                    )
                    Box(
                        Modifier.dMaterial(
                                DMaterial.ultraThinMaterial,
                                RoundedCornerShape(
                                    theme.size.s8,
                                ),
                                theme.color.grayscaleHeader,
                            )
                            .padding(
                                horizontal = theme.size.s8,
                                vertical = theme.size.s4,
                            ),
                    ) {
                        DText(
                            title,
                            theme.typography.textSmall,
                            theme.color.grayscaleBackground,
                            TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                },
            ) { measurables, _ ->
                val markerSize = theme.size.s48.roundToPx()
                val dot =
                    measurables[0].measure(
                        Constraints.fixed(
                            theme.size.s12.roundToPx(),
                            theme.size.s12.roundToPx(),
                        ),
                    )
                val label =
                    measurables[1].measure(
                        Constraints(
                            maxWidth =
                                (theme.size.s64 * 3 + theme.size.s8 * 2)
                                    .roundToPx(),
                        ),
                    )
                layout(
                    markerSize,
                    markerSize,
                ) {
                    dot.placeRelative(
                        (markerSize - dot.width) / 2,
                        (markerSize - dot.height) / 2,
                    )
                    label.placeRelative(
                        (markerSize - label.width) / 2,
                        (markerSize - dot.height) / 2 -
                            label.height -
                            theme.size.s8.roundToPx(),
                    )
                }
            }
        },
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
