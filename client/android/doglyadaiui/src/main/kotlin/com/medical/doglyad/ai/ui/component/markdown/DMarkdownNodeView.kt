package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.commonmark.ext.gfm.tables.*
import org.commonmark.ext.task.list.items.TaskListItemMarker
import org.commonmark.node.*

@Composable
internal fun DMarkdownNodeView(
    node: Node,
    textColor: Color?,
    textStyle: TextStyle? = null,
) {
    val theme = DTheme.current
    when (node) {
        is Paragraph,
        is Heading -> {
            val kind =
                if (node is Heading)
                    DStreamingMarkdownBlock.Content.Kind
                        .Heading(
                            node.level,
                        )
                else DStreamingMarkdownBlock.Content.Kind.Paragraph
            DMarkdownInlineContentView(
                node,
                kind,
                textColor,
                textStyle,
            )
        }
        is BlockQuote ->
            Column(
                Modifier.padding(
                    start = 28.dp,
                    end = 14.dp,
                ),
            ) {
                DStreamingMarkdownParser.children(
                        node,
                    )
                    .forEach { child ->
                        DMarkdownNodeView(
                            child,
                            textColor
                                ?: theme.color.grayscaleBody,
                            theme.typography.textSmall.copy(
                                fontStyle = FontStyle.Italic,
                            ),
                        )
                    }
            }
        is FencedCodeBlock ->
            DText(
                node.literal.trimEnd(
                    '\n',
                ),
                font =
                    theme.typography.textSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 14.95.sp,
                    ),
                color = textColor,
                modifier =
                    Modifier.horizontalScroll(
                            rememberScrollState(),
                        )
                        .background(
                            theme.color.primaryBackgroundStrong
                                .copy(
                                    alpha = .35f,
                                ),
                        )
                        .padding(
                            start = 16.dp,
                        ),
            )
        is IndentedCodeBlock ->
            DText(
                node.literal.trimEnd(
                    '\n',
                ),
                font =
                    theme.typography.textSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 14.95.sp,
                    ),
                color = textColor,
                modifier =
                    Modifier.horizontalScroll(
                            rememberScrollState(),
                        )
                        .background(
                            theme.color.primaryBackgroundStrong
                                .copy(
                                    alpha = .35f,
                                ),
                        )
                        .padding(
                            start = 16.dp,
                        ),
            )
        is ThematicBreak ->
            Box(
                Modifier.fillMaxWidth()
                    .height(
                        1.dp,
                    )
                    .background(
                        theme.color.grayscaleLine,
                    ),
            )
        is ListBlock ->
            Column {
                DStreamingMarkdownParser.children(
                        node,
                    )
                    .forEachIndexed { index, item ->
                        val children =
                            DStreamingMarkdownParser
                                .children(
                                    item,
                                )
                        val task =
                            children.filterIsInstance<TaskListItemMarker>().firstOrNull()
                                ?: children
                                    .flatMap {
                                        DStreamingMarkdownParser
                                            .children(
                                                it,
                                            )
                                    }
                                    .filterIsInstance<TaskListItemMarker>()
                                    .firstOrNull()
                        Row(
                            Modifier.padding(
                                bottom =
                                    if (node.isTight) 0.dp
                                    else 16.dp,
                            ),
                        ) {
                            if (task != null)
                                DCheck(
                                    task.isChecked,
                                )
                            else
                                DText(
                                    if (node is OrderedList)
                                        "${node.markerStartNumber+index}${node.markerDelimiter}"
                                    else "•",
                                    color = textColor,
                                    modifier =
                                        Modifier.widthIn(
                                            min = 24.dp,
                                        ),
                                )
                            Column(
                                Modifier.weight(
                                    1f,
                                ),
                            ) {
                                children.forEach {
                                    DMarkdownNodeView(
                                        it,
                                        textColor,
                                        textStyle,
                                    )
                                }
                            }
                        }
                    }
            }
        is TableBlock ->
            DMarkdownTableView(
                node,
                textColor,
            )
        is HtmlBlock ->
            DText(
                node.literal,
                color = textColor,
            )
        is TaskListItemMarker -> Unit
        else ->
            Column {
                DStreamingMarkdownParser.children(
                        node,
                    )
                    .forEachIndexed { index, child ->
                        if (index > 0)
                            Spacer(
                                Modifier.height(
                                    if (child is Heading) 24.dp
                                    else 16.dp,
                                ),
                            )
                        DMarkdownNodeView(
                            child,
                            textColor,
                            textStyle,
                        )
                    }
            }
    }
}
