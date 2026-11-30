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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DText(
    text: String,
    font: TextStyle? = null,
    color: Color? = null,
    alignment: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Text(
        text,
        modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
        style = font ?: DTheme.current.typography.textMedium,
        color =
            color ?: DTheme.current.color.grayscaleHeader,
        textAlign = alignment,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun DText(
    text: androidx.compose.ui.text.AnnotatedString,
    font: TextStyle? = null,
    color: Color? = null,
    alignment: TextAlign = TextAlign.Start,
    modifier: Modifier = Modifier,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Text(
        text,
        modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
        style = font ?: DTheme.current.typography.textMedium,
        color =
            color ?: DTheme.current.color.grayscaleHeader,
        textAlign = alignment,
    )
}
