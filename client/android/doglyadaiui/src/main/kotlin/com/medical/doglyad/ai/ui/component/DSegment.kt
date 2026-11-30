package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun <T> DSegment(
    currentValue: T?,
    items: List<DSegmentItem<T>>,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Row(
        Modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        items.forEach { item ->
            val isSelected = currentValue == item.value
            val background =
                if (isSelected)
                    Modifier.background(
                        theme.color.gradientPrimaryWeak,
                        CircleShape,
                    )
                else
                    Modifier.background(
                        theme.color.grayscaleBackground,
                        CircleShape,
                    )
            Box(
                Modifier.weight(
                        1f,
                    )
                    .clip(
                        CircleShape,
                    )
                    .then(
                        background,
                    )
                    .clickable(
                        enabled = !isDisabled,
                        onClick = item.action,
                    )
                    .padding(
                        theme.size.s8,
                    )
                    .semantics { selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                DText(
                    item.title,
                    font = theme.typography.linkSmall,
                    color =
                        if (isSelected) theme.color.grayscaleBackground
                        else theme.color.grayscaleHeader,
                )
            }
        }
    }
}
