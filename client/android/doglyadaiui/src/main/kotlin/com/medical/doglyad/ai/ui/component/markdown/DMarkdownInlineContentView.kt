package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import org.commonmark.node.Node

@Composable
internal fun DMarkdownInlineContentView(
    node: Node,
    kind: DStreamingMarkdownBlock.Content.Kind,
    textColor: Color?,
    textStyle: TextStyle?,
) {
    val theme = DTheme.current
    val block =
        remember(
            node,
            kind,
        ) {
            DStreamingMarkdownBlock(
                "document",
                DStreamingMarkdownBlock.Content(
                    kind,
                    "",
                    DStreamingMarkdownParser.inlines(
                        node,
                    ),
                ),
                emptyList(),
            )
        }
    DText(
        DStreamingMarkdownTextRenderer.text(
            block,
            Double.POSITIVE_INFINITY,
            theme.color,
            textColor,
            textStyle,
        ),
        font = textStyle ?: theme.typography.textMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}
