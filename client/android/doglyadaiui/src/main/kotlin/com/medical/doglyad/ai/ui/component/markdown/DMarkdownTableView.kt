package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.commonmark.ext.gfm.tables.TableBlock
import org.commonmark.ext.gfm.tables.TableCell

@Composable
internal fun DMarkdownTableView(
    node: TableBlock,
    textColor: Color?,
) {
    val theme = DTheme.current
    val rows =
        DStreamingMarkdownParser.children(
                node,
            )
            .flatMap {
                DStreamingMarkdownParser.children(
                    it,
                )
            }
            .map { row ->
                DStreamingMarkdownParser.children(
                        row,
                    )
                    .filterIsInstance<TableCell>()
            }
    val columns = rows.maxOfOrNull { it.size } ?: 0
    if (columns == 0) return
    BoxWithConstraints {
        val viewportWidth =
            with(
                LocalDensity.current,
            ) {
                maxWidth.roundToPx()
            }
        Layout(
            modifier =
                Modifier.horizontalScroll(
                        rememberScrollState(),
                    )
                    .border(
                        1.dp,
                        theme.color.grayscaleLine,
                    ),
            content = {
                rows.forEach { row ->
                    repeat(
                        columns,
                    ) { column ->
                        val cell =
                            row.getOrNull(
                                column,
                            )
                        val font =
                            if (cell?.isHeader == true) theme.typography.linkSmall
                            else theme.typography.textMedium
                        Box(
                            Modifier.border(
                                    .5.dp,
                                    theme.color.grayscaleLine,
                                )
                                .padding(
                                    horizontal = 11.52.dp,
                                    vertical = 5.6.dp,
                                ),
                        ) {
                            if (cell != null) {
                                val block =
                                    DStreamingMarkdownBlock(
                                        "cell",
                                        DStreamingMarkdownBlock
                                            .Content(
                                                DStreamingMarkdownBlock.Content.Kind
                                                    .Paragraph,
                                                "",
                                                DStreamingMarkdownParser
                                                    .inlines(
                                                        cell,
                                                    ),
                                            ),
                                        emptyList(),
                                    )
                                DText(
                                    DStreamingMarkdownTextRenderer
                                        .text(
                                            block,
                                            Double
                                                .POSITIVE_INFINITY,
                                            theme.color,
                                            textColor,
                                            font,
                                        ),
                                    font = font,
                                    alignment =
                                        when (cell.alignment) {
                                            TableCell.Alignment.CENTER -> TextAlign.Center
                                            TableCell.Alignment.RIGHT -> TextAlign.End
                                            TableCell.Alignment.LEFT,
                                            null -> TextAlign.Start
                                        },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            val minimums =
                IntArray(
                    columns,
                ) { column ->
                    rows.indices.maxOf { row ->
                        measurables[row * columns + column]
                            .minIntrinsicWidth(
                                Constraints.Infinity,
                            )
                    }
                }
            val preferred =
                IntArray(
                    columns,
                ) { column ->
                    rows.indices.maxOf { row ->
                        measurables[row * columns + column]
                            .maxIntrinsicWidth(
                                Constraints.Infinity,
                            )
                    }
                }
            val available =
                (viewportWidth - minimums.sum())
                    .coerceAtLeast(
                        0,
                    )
            val requested =
                (preferred.sum() - minimums.sum())
                    .coerceAtLeast(
                        1,
                    )
            val widths =
                IntArray(
                    columns,
                ) { column ->
                    minimums[column] +
                        ((preferred[column] - minimums[column]) *
                                minOf(
                                    1f,
                                    available.toFloat() /
                                        requested,
                                ))
                            .roundToInt()
                }
            val heights =
                rows.indices.map { row ->
                    (0 until columns).maxOf { column ->
                        measurables[row * columns + column]
                            .minIntrinsicHeight(
                                widths[column],
                            )
                    }
                }
            val cells =
                measurables.mapIndexed { index, measurable ->
                    measurable.measure(
                        Constraints.fixed(
                            widths[index % columns],
                            heights[index / columns],
                        ),
                    )
                }
            layout(
                constraints.constrainWidth(
                    widths.sum(),
                ),
                constraints.constrainHeight(
                    heights.sum(),
                ),
            ) {
                var y = 0
                rows.indices.forEach { row ->
                    var x = 0
                    repeat(
                        columns,
                    ) { column ->
                        cells[row * columns + column]
                            .placeRelative(
                                x,
                                y,
                            )
                        x += widths[column]
                    }
                    y += heights[row]
                }
            }
        }
    }
}
