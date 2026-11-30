package com.medical.doglyad.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*

@Composable
internal fun DShimmerPreviewSurface(
    label: String,
    cornerRadius: Dp,
    height: Dp = 56.dp,
) {
    Box(
        Modifier.fillMaxWidth()
            .height(
                height,
            )
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Blue,
                        Color(
                            0xff4b0082,
                        ),
                    ),
                ),
                RoundedCornerShape(
                    cornerRadius,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        DText(
            label,
            DTheme.current.typography.linkSmall,
            Color.White,
        )
    }
}

@Preview(
    name = "Card",
)
@Composable
private fun DShimmerCardPreview() {
    DThemeWrapperModifier {
        Box(
            Modifier.padding(
                    16.dp,
                )
                .dShimmer(
                    cornerRadius = 24.dp,
                ),
        ) {
            DShimmerPreviewSurface(
                "Premium card",
                24.dp,
                120.dp,
            )
        }
    }
}

@Preview(
    name = "Corner radius comparison",
)
@Composable
private fun DShimmerCornerRadiusPreview() {
    DThemeWrapperModifier {
        Column(
            Modifier.padding(
                16.dp,
            ),
            verticalArrangement =
                Arrangement.spacedBy(
                    24.dp,
                ),
        ) {
            DShimmerPreviewSurface(
                "cornerRadius 0",
                0.dp,
            )
            Box(
                Modifier.dShimmer(
                    cornerRadius = 0.dp,
                ),
            ) {
                DShimmerPreviewSurface(
                    "cornerRadius 0",
                    0.dp,
                )
            }
            Box(
                Modifier.dShimmer(
                    cornerRadius = 12.dp,
                ),
            ) {
                DShimmerPreviewSurface(
                    "cornerRadius 12",
                    12.dp,
                )
            }
            Box(
                Modifier.dShimmer(
                    cornerRadius = 28.dp,
                ),
            ) {
                DShimmerPreviewSurface(
                    "cornerRadius 28",
                    28.dp,
                )
            }
        }
    }
}
