package com.medical.doglyad.ai.ui

import com.medical.doglyad.ai.ui.DStreamingMarkdownBlock.Content
import com.medical.doglyad.ai.ui.DStreamingMarkdownBlock.Content.Inline
import org.commonmark.Extension
import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.ext.gfm.strikethrough.Strikethrough
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.ext.task.list.items.TaskListItemMarker
import org.commonmark.ext.task.list.items.TaskListItemsExtension
import org.commonmark.node.*
import org.commonmark.parser.IncludeSourceSpans
import org.commonmark.parser.Parser
import org.commonmark.renderer.markdown.MarkdownRenderer

object DStreamingMarkdownParser {
    private val extensions: List<Extension> =
        listOf(
            AutolinkExtension.create(),
            StrikethroughExtension.create(),
            TablesExtension.create(),
            TaskListItemsExtension.create(),
        )
    private val parser =
        Parser.builder()
            .extensions(
                extensions,
            )
            .includeSourceSpans(
                IncludeSourceSpans.BLOCKS,
            )
            .build()
    private val renderer =
        MarkdownRenderer.builder()
            .extensions(
                extensions,
            )
            .build()

    fun parse(
        markdown: String,
    ): List<Content> =
        if (markdown.isEmpty()) emptyList()
        else
            children(
                    parseDocument(
                        markdown,
                    ),
                )
                .flatMap {
                    blocks(
                        it,
                        markdown,
                    )
                }

    internal fun parseDocument(
        markdown: String,
    ): Node =
        parser.parse(
            markdown,
        )

    internal fun children(
        node: Node,
    ): List<Node> =
        generateSequence(
                node.firstChild,
            ) {
                it.next
            }
            .filterNot { it is LinkReferenceDefinition }
            .toList()

    internal fun imageRuns(
        node: Node,
        style: Inline.Style =
            Inline.Style(
                0,
            ),
        link: String? = null,
    ): List<DMarkdownInlineRun> {
        if (node is Image)
            return listOf(
                DMarkdownInlineRun.Image(
                    node.destination,
                    inlines(
                            node,
                        )
                        .joinToString(
                            "",
                        ) {
                            it.text
                        },
                    link,
                ),
            )
        if (
            !contains(
                node,
            ) {
                it is Image
            }
        )
            return listOf(
                DMarkdownInlineRun.Text(
                    inlines(
                        node,
                        style,
                        link,
                    ),
                ),
            )
        val nestedStyle =
            when (node) {
                is StrongEmphasis ->
                    style.union(
                        Inline.Style.strong,
                    )
                is Emphasis ->
                    style.union(
                        Inline.Style.emphasis,
                    )
                is Strikethrough ->
                    style.union(
                        Inline.Style.strikethrough,
                    )
                else -> style
            }
        val runs =
            children(
                    node,
                )
                .flatMap {
                    imageRuns(
                        it,
                        nestedStyle,
                        if (node is Link) node.destination
                        else link,
                    )
                }
        return runs.fold(
            mutableListOf(),
        ) { result, run ->
            val previous = result.lastOrNull()
            if (previous is DMarkdownInlineRun.Text && run is DMarkdownInlineRun.Text)
                result[result.lastIndex] =
                    DMarkdownInlineRun.Text(
                        previous.inlines + run.inlines,
                    )
            else
                result.add(
                    run,
                )
            result
        }
    }

    internal fun inlines(
        node: Node,
        style: Inline.Style =
            Inline.Style(
                0,
            ),
        link: String? = null,
    ): List<Inline> =
        when (node) {
            is Text ->
                listOf(
                    Inline(
                        node.literal,
                        style,
                        link,
                    ),
                )
            is HtmlInline ->
                listOf(
                    Inline(
                        node.literal,
                        style,
                        link,
                    ),
                )
            is Code ->
                listOf(
                    Inline(
                        node.literal,
                        style.union(
                            Inline.Style.code,
                        ),
                        link,
                    ),
                )
            is SoftLineBreak ->
                listOf(
                    Inline(
                        " ",
                        style,
                        link,
                    ),
                )
            is HardLineBreak ->
                listOf(
                    Inline(
                        "\n",
                        style,
                        link,
                    ),
                )
            else -> {
                val nestedStyle =
                    when (node) {
                        is StrongEmphasis ->
                            style.union(
                                Inline.Style.strong,
                            )
                        is Emphasis ->
                            style.union(
                                Inline.Style.emphasis,
                            )
                        is Strikethrough ->
                            style.union(
                                Inline.Style.strikethrough,
                            )
                        else -> style
                    }
                val nestedLink = if (node is Link) node.destination else link
                children(
                        node,
                    )
                    .flatMap {
                        inlines(
                            it,
                            nestedStyle,
                            nestedLink,
                        )
                    }
            }
        }

    private fun blocks(
        node: Node,
        source: String,
    ): List<Content> {
        if (
            node is ListBlock &&
                !contains(
                    node,
                ) {
                    it is TaskListItemMarker
                }
        ) {
            val result = mutableListOf<Content>()
            children(
                    node,
                )
                .forEachIndexed { index, item ->
                    val items =
                        children(
                                item,
                            )
                            .flatMap {
                                blocks(
                                    it,
                                    source,
                                )
                            }
                            .map {
                                it.copy(
                                    indent = it.indent + 1,
                                    bottomMargin =
                                        if (node.isTight) 0.0
                                        else it.bottomMargin,
                                )
                            }
                            .toMutableList()
                    if (items.isNotEmpty()) {
                        val marker =
                            if (node is OrderedList)
                                "${node.markerStartNumber+index}${node.markerDelimiter}"
                            else "•"
                        items[0] =
                            items[0].copy(
                                marker = marker,
                            )
                    }
                    result.addAll(
                        items,
                    )
                }
            if (result.isNotEmpty())
                result[result.lastIndex] =
                    result
                        .last()
                        .copy(
                            bottomMargin = 16.0,
                        )
            return result
        }
        val markdown =
            serialized(
                node,
                source,
            )
        if (
            (node is Paragraph || node is Heading) &&
                !contains(
                    node,
                ) {
                    it is Image || it is HtmlInline
                }
        ) {
            val kind =
                if (node is Heading)
                    Content.Kind.Heading(
                        node.level,
                    )
                else Content.Kind.Paragraph
            return listOf(
                Content(
                    kind,
                    markdown,
                    children(
                            node,
                        )
                        .flatMap {
                            inlines(
                                it,
                            )
                        },
                    topMargin =
                        if (node is Heading) 24.0 else 0.0,
                    bottomMargin =
                        if (node is Heading) 8.0 else 16.0,
                ),
            )
        }
        return listOf(
            Content(
                Content.Kind.Fallback,
                markdown,
                emptyList(),
                topMargin =
                    if (node is ThematicBreak) 32.0 else 0.0,
                bottomMargin =
                    if (node is ThematicBreak) 32.0 else 16.0,
            ),
        )
    }

    private fun contains(
        node: Node,
        predicate: (Node) -> Boolean,
    ): Boolean =
        predicate(
            node,
        ) ||
            children(
                    node,
                )
                .any {
                    contains(
                        it,
                        predicate,
                    )
                }

    private fun serialized(
        node: Node,
        source: String,
    ): String {

        if (
            contains(
                node,
            ) {
                it is TaskListItemMarker
            }
        ) {
            val spans = node.sourceSpans
            if (spans.isNotEmpty())
                return source
                    .substring(
                        spans.first().inputIndex,
                        spans.last().inputIndex +
                            spans.last().length,
                    )
                    .trimEnd(
                        '\n',
                        '\r',
                    )
        }
        return renderer
            .render(
                node,
            )
            .trimEnd(
                '\n',
                '\r',
            )
    }
}
