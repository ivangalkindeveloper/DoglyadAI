package com.medical.doglyad.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

@Composable
fun DMessageCard(
    type: DMessageType,
    title: String,
    description: String? = null,
    alignment: TextAlign = TextAlign.Start,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val horizontalAlignment =
        when (alignment) {
            TextAlign.Center -> Alignment.CenterHorizontally
            TextAlign.End -> Alignment.End
            else -> Alignment.Start
        }
    val background =
        when (type) {
            DMessageType.success -> theme.color.gradientSuccess
            DMessageType.error -> theme.color.gradientDanger
        }
    Column(
        Modifier.fillMaxWidth()
            .background(
                background,
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .padding(
                horizontal = theme.size.s16,
                vertical = theme.size.s12,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        horizontalAlignment = horizontalAlignment,
    ) {
        DText(
            title,
            font = theme.typography.linkSmall,
            color = theme.color.grayscaleBackground,
            alignment = alignment,
        )
        if (description != null)
            DText(
                description,
                font = theme.typography.textXSmall,
                color = theme.color.grayscaleBackground,
                alignment = alignment,
            )
    }
}
