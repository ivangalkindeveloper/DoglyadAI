package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DAssetScaleImage(
    @DrawableRes resource: Int,
    widthScale: DAssetImageWidthScale,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    DAssetImage(
        resource,
        modifier =
            Modifier.width(
                DTheme.current.size.screenWidth *
                    widthScale.rawValue,
            ),
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
