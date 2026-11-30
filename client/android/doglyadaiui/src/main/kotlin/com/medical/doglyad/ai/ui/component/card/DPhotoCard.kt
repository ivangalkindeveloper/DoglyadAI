package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DPhotoCard(
    image: ImageBitmap,
    configuration: DPhotoCardConfiguration =
        DPhotoCardConfiguration(),
    onTap: (() -> Unit)? = null,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = "photoCard.image",
) {
    val theme = DTheme.current
    Box {
        Image(
            image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier.padding(
                        top =
                            if (configuration.isBadgeVisible) theme.size.s8
                            else 0.dp,
                        end =
                            if (configuration.isBadgeVisible) theme.size.s8
                            else 0.dp,
                    )
                    .size(
                        theme.size.s64,
                    )
                    .clip(
                        RoundedCornerShape(
                            theme.size.cardCornerRadius,
                        ),
                    )
                    .clickable(
                        enabled =
                            !isDisabled && onTap != null,
                        onClick = { onTap?.invoke() },
                    )
                    .dAccessibility(
                        accessibilityElement,
                        accessibilityIdentifier,
                    ),
        )
        configuration.badge?.let { badge ->
            Box(
                Modifier.align(
                    Alignment.TopEnd,
                ),
            ) {
                DPhotoCardBadgeView(
                    badge,
                    isDisabled,
                )
            }
        }
    }
}
