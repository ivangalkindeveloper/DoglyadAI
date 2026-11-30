package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DStreamingMarkdownBlockView(
    block: DStreamingMarkdownBlock,
    date: Double,
    textColor: Color?,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    Row(
        Modifier.dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            )
            .fillMaxWidth()
            .padding(
                start =
                    (maxOf(
                            0,
                            block.content.indent - 1,
                        ) * 24)
                        .dp,
            ),
    ) {
        if (block.content.indent > 0)
            DText(
                block.content.marker.orEmpty(),
                color = textColor,
                modifier =
                    Modifier.widthIn(
                        min = 24.dp,
                    ),
            )
        when (block.content.kind) {
            DStreamingMarkdownBlock.Content.Kind.Paragraph,
            is DStreamingMarkdownBlock.Content.Kind.Heading ->
                DText(
                    DStreamingMarkdownTextRenderer.text(
                        block,
                        date,
                        DTheme.current.color,
                        textColor,
                    ),
                    font =
                        DTheme.current.typography.textMedium
                            .copy(
                                lineHeight =
                                    if (
                                        block.content.kind ==
                                            DStreamingMarkdownBlock.Content.Kind.Paragraph
                                    )
                                        18.4.sp
                                    else
                                        androidx.compose.ui.unit.TextUnit
                                            .Unspecified,
                            ),
                    modifier =
                        Modifier.weight(
                            1f,
                        ),
                )
            DStreamingMarkdownBlock.Content.Kind.Fallback ->
                DMarkdown(
                    block.content.markdown,
                    textColor,
                )
        }
    }
}
