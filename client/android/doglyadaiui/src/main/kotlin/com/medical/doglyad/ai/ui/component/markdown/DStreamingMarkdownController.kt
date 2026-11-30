package com.medical.doglyad.ai.ui

import androidx.compose.runtime.*
import java.util.UUID
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

class DStreamingMarkdownController
constructor(
    streamID: String? = null,
    content: String = "",
    isStreaming: Boolean = false,
) {
    var blocks: List<DStreamingMarkdownBlock> by
        mutableStateOf(
            emptyList(),
        )
        private set

    var animationEnd: Double? by
        mutableStateOf(
            null,
        )
        private set

    private var streamID: String? = streamID
    private var content: String = content
    private var isStreaming: Boolean = isStreaming

    init {
        val date = System.nanoTime() / 1e9
        blocks =
            DStreamingMarkdownParser.parse(
                    content,
                )
                .map { item ->
                    DStreamingMarkdownBlock(
                        UUID.randomUUID().toString(),
                        item,
                        if (isStreaming && item.text.isNotEmpty())
                            listOf(
                                DStreamingMarkdownBlock
                                    .Reveal(
                                        0 until
                                            item.text.length,
                                        date,
                                    ),
                            )
                        else emptyList(),
                    )
                }
        animationEnd =
            if (blocks.any { it.reveals.isNotEmpty() })
                date + DStreamingMarkdownBlock.Reveal.duration
            else null
    }

    fun update(
        streamID: String,
        content: String,
        isStreaming: Boolean,
        date: Double = System.nanoTime() / 1e9,
    ) {
        if (this.streamID == streamID && this.content == content && this.isStreaming == isStreaming)
            return
        val previous = if (this.streamID == streamID) blocks else emptyList()
        this.streamID = streamID
        this.content = content
        this.isStreaming = isStreaming
        val parsed =
            DStreamingMarkdownParser.parse(
                content,
            )
        val matches =
            matchingIndices(
                parsed,
                previous,
            )
        blocks =
            parsed.mapIndexed { index, item ->
                val old = matches[index]?.let { previous[it] }
                DStreamingMarkdownBlock(
                    old?.id ?: UUID.randomUUID().toString(),
                    item,
                    if (isStreaming)
                        reveals(
                            item,
                            old,
                            date,
                        )
                    else emptyList(),
                )
            }
        animationEnd =
            blocks
                .flatMap { it.reveals }
                .maxOfOrNull { it.date + DStreamingMarkdownBlock.Reveal.duration }
    }

    suspend fun finishAnimation() {
        val deadline = animationEnd ?: return
        delay(
            ((deadline - System.nanoTime() / 1e9)
                    .coerceAtLeast(
                        0.0,
                    ) * 1000)
                .toLong(),
        )
        currentCoroutineContext().ensureActive()
        if (animationEnd == deadline) animationEnd = null
    }

    private fun matchingIndices(
        parsed: List<DStreamingMarkdownBlock.Content>,
        previous: List<DStreamingMarkdownBlock>,
    ): List<Int?> {
        val matches =
            MutableList<Int?>(
                parsed.size,
            ) {
                null
            }
        val used = mutableSetOf<Int>()
        parsed.indices.forEach { index ->
            previous.indices
                .firstOrNull { it !in used && previous[it].content == parsed[index] }
                ?.let {
                    matches[index] = it
                    used.add(
                        it,
                    )
                }
        }
        parsed.indices
            .filter { matches[it] == null }
            .forEach { index ->
                val lower =
                    matches
                        .take(
                            index,
                        )
                        .filterNotNull()
                        .lastOrNull()
                        ?.plus(
                            1,
                        ) ?: 0
                val upper =
                    matches
                        .drop(
                            index + 1,
                        )
                        .filterNotNull()
                        .firstOrNull() ?: previous.size
                previous.indices
                    .firstOrNull {
                        it >= lower &&
                            it < upper &&
                            it !in used &&
                            previous[it].content.kind == parsed[index].kind
                    }
                    ?.let {
                        matches[index] = it
                        used.add(
                            it,
                        )
                    }
            }
        return matches
    }

    private fun reveals(
        content: DStreamingMarkdownBlock.Content,
        previous: DStreamingMarkdownBlock?,
        date: Double,
    ): List<DStreamingMarkdownBlock.Reveal> {
        val text = content.text
        if (text.isEmpty()) return emptyList()
        val oldText = previous?.content?.text.orEmpty()
        if (
            !text.startsWith(
                oldText,
            )
        )
            return emptyList()
        val result =
            previous
                ?.reveals
                ?.filter {
                    it.opacity(
                        date,
                    ) < 1.0
                }
                ?.toMutableList() ?: mutableListOf()
        if (text.length > oldText.length)
            result.add(
                DStreamingMarkdownBlock.Reveal(
                    oldText.length until text.length,
                    date,
                ),
            )
        return result
    }
}
