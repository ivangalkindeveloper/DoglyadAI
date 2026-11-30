package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Composable
fun DAssetImage(
    @DrawableRes resource: Int,
    contentMode: ContentScale = ContentScale.Fit,
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Image(
        painterResource(
            resource,
        ),
        contentDescription = null,
        contentScale = contentMode,
        modifier =
            modifier.dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    )
}
