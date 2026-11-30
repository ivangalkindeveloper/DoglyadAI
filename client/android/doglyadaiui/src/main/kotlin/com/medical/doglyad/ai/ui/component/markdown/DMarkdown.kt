package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun DMarkdown(
    content: String,
    textColor: Color? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val document =
        remember(
            content,
        ) {
            DStreamingMarkdownParser.parseDocument(
                content,
            )
        }
    Column(
        Modifier.fillMaxWidth()
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    ) {
        DMarkdownNodeView(
            document,
            textColor,
        )
    }
}
