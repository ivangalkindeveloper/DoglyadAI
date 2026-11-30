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
    val runs =
        remember(
            node,
        ) {
            DStreamingMarkdownParser.imageRuns(
                node,
            )
        }
    Column {
        runs.forEach { run ->
            when (run) {
                is DMarkdownInlineRun.Image ->
                    DMarkdownImageView(
                        run,
                    )
                is DMarkdownInlineRun.Text -> {
                    val block =
                        DStreamingMarkdownBlock(
                            "document",
                            DStreamingMarkdownBlock.Content(
                                kind,
                                "",
                                run.inlines,
                            ),
                            emptyList(),
                        )
                    DText(
                        DStreamingMarkdownTextRenderer.text(
                            block,
                            Double.POSITIVE_INFINITY,
                            theme.color,
                            textColor,
                            textStyle,
                        ),
                        font =
                            textStyle
                                ?: theme.typography
                                    .textMedium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
