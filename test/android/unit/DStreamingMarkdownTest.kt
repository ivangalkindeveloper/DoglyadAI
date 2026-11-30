package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DStreamingMarkdownBlock.Content
import org.junit.Assert.*
import org.junit.Test

class DStreamingMarkdownTest constructor() {
    @Test
    fun parsesHeadingsInlineStylesAndNestedLists() {
        val blocks =
            DStreamingMarkdownParser.parse(
                "### Описание\nКонтуры **ровные**, *чёткие*. `45 мм`. ~~нет~~ [Источник](https://example.com).\n\n3. Правая доля\n   - Размеры сохранены\n4. Левая доля",
            )
        assertEquals(
            5,
            blocks.size,
        )
        assertEquals(
            Content.Kind.Heading(
                3,
            ),
            blocks[0].kind,
        )
        assertEquals(
            8.0,
            blocks[0].bottomMargin,
            0.0,
        )
        assertEquals(
            "Контуры ровные, чёткие. 45 мм. нет Источник.",
            blocks[1].text,
        )
        assertTrue(
            blocks[1].inlines.any {
                it.text == "ровные" && Content.Inline.Style.strong in it.style
            },
        )
        assertTrue(
            blocks[1].inlines.any {
                it.text == "чёткие" && Content.Inline.Style.emphasis in it.style
            },
        )
        assertTrue(
            blocks[1].inlines.any {
                it.text == "45 мм" && Content.Inline.Style.code in it.style
            },
        )
        assertTrue(
            blocks[1].inlines.any {
                it.text == "нет" && Content.Inline.Style.strikethrough in it.style
            },
        )
        assertTrue(
            blocks[1].inlines.any {
                it.link == "https://example.com"
            },
        )
        assertEquals(
            "3.",
            blocks[2].marker,
        )
        assertEquals(
            "•",
            blocks[3].marker,
        )
        assertEquals(
            2,
            blocks[3].indent,
        )
        assertEquals(
            "4.",
            blocks[4].marker,
        )
    }

    @Test
    fun preservesComplexMarkdownAsFallbackBlocks() {
        val blocks =
            DStreamingMarkdownParser.parse(
                "| Доля | Размер |\n| --- | --- |\n| Правая | 45 мм |\n\n```json\n{\"value\": 45}\n```\n\n> Цитата\n\n![Снимок](https://example.com/image.png)\n\n- [x] Проверено",
            )
        assertEquals(
            5,
            blocks.size,
        )
        assertTrue(
            blocks.all {
                it.kind == Content.Kind.Fallback && it.markdown.isNotEmpty()
            },
        )
        assertTrue(
            blocks[0]
                .markdown
                .contains(
                    "Правая",
                ),
        )
        assertTrue(
            blocks[1]
                .markdown
                .contains(
                    "\"value\": 45",
                ),
        )
        assertTrue(
            blocks[3]
                .markdown
                .contains(
                    "https://example.com/image.png",
                ),
        )
        assertTrue(
            blocks[4]
                .markdown
                .contains(
                    "[x]",
                ),
        )
    }

    @Test
    fun resolvesReferenceLinksAndEscapesWithoutLosingText() {
        val block =
            DStreamingMarkdownParser.parse(
                    "[Описание][ref] &amp; \\*текст\\*\n\n[ref]: https://example.com",
                )
                .single()
        assertEquals(
            "Описание & *текст*",
            block.text,
        )
        assertEquals(
            "https://example.com",
            block.inlines.first().link,
        )
    }

    @Test
    fun appendedTextKeepsBlockIdentityAndRevealsOnlyTheSuffix() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "### Описание\nКонтуры ровные",
            true,
            1000.0,
        )
        val initial = controller.blocks
        controller.update(
            "stream",
            "### Описание\nКонтуры ровные, чёткие.",
            true,
            1001.0,
        )
        assertEquals(
            initial.map { it.id },
            controller.blocks.map { it.id },
        )
        assertTrue(
            controller.blocks[0].reveals.isEmpty(),
        )
        val reveal = controller.blocks[1].reveals.single()
        assertEquals(
            "Контуры ровные".length until
                "Контуры ровные, чёткие.".length,
            reveal.range,
        )
        assertEquals(
            0.0,
            reveal.opacity(
                1001.0,
            ),
            0.0,
        )
        assertEquals(
            .5,
            reveal.opacity(
                1001.075,
            ),
            .001,
        )
    }

    @Test
    fun rapidUpdatesDoNotRestartThePreviousReveal() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Контуры",
            true,
            1000.0,
        )
        controller.update(
            "stream",
            "Контуры ровные",
            true,
            1000.05,
        )
        assertEquals(
            listOf(
                1000.0,
                1000.05,
            ),
            controller.blocks.single().reveals.map {
                it.date
            },
        )
        assertEquals(
            listOf(
                0 until 7,
                7 until 14,
            ),
            controller.blocks.single().reveals.map {
                it.range
            },
        )
    }

    @Test
    fun closingEmphasisDoesNotFadeExistingWordsAgain() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Контуры **ровные",
            true,
            1000.0,
        )
        val id = controller.blocks.single().id
        controller.update(
            "stream",
            "Контуры **ровные**",
            true,
            1000.05,
        )
        assertEquals(
            id,
            controller.blocks.single().id,
        )
        assertEquals(
            "Контуры ровные",
            controller.blocks.single().content.text,
        )
        assertTrue(
            controller.blocks.single().reveals.isEmpty(),
        )
        assertTrue(
            Content.Inline.Style.strong in
                controller.blocks
                    .single()
                    .content
                    .inlines
                    .last()
                    .style,
        )
    }

    @Test
    fun correctionsPreserveUnchangedBlocksAndReplaceOnlyAffectedText() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Размер 45 мм.\n\nЗаключение.",
            true,
            1000.0,
        )
        val ids = controller.blocks.map { it.id }
        controller.update(
            "stream",
            "Размер 43 мм.\n\nЗаключение.",
            true,
            1001.0,
        )
        assertEquals(
            ids,
            controller.blocks.map { it.id },
        )
        assertEquals(
            "Размер 43 мм.",
            controller.blocks[0].content.text,
        )
        assertTrue(
            controller.blocks.all { it.reveals.isEmpty() },
        )
    }

    @Test
    fun insertionAndDuplicateParagraphsKeepDistinctStableIdentities() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Повтор.\n\nПовтор.",
            true,
            1000.0,
        )
        val ids = controller.blocks.map { it.id }
        assertEquals(
            2,
            ids.toSet().size,
        )
        controller.update(
            "stream",
            "### Описание\nПовтор.\n\nПовтор.",
            true,
            1001.0,
        )
        assertEquals(
            ids,
            controller.blocks
                .drop(
                    1,
                )
                .map { it.id },
        )
    }

    @Test
    fun completionImmediatelyRevealsTextAndNewStreamReplacesIdentity() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Текст",
            true,
            1000.0,
        )
        val id = controller.blocks.single().id
        controller.update(
            "stream",
            "Текст полностью.",
            false,
            1000.02,
        )
        assertEquals(
            id,
            controller.blocks.single().id,
        )
        assertTrue(
            controller.blocks.single().reveals.isEmpty(),
        )
        assertNull(
            controller.animationEnd,
        )
        controller.update(
            "new-stream",
            "Текст полностью.",
            true,
            1001.0,
        )
        assertNotEquals(
            id,
            controller.blocks.single().id,
        )
        assertEquals(
            0 until "Текст полностью.".length,
            controller.blocks.single().reveals.single().range,
        )
    }

    @Test
    fun emojiAppendKeepsUnicodeTextAndEmptySnapshotClearsTheAnimation() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "👩‍⚕️ Размер",
            true,
            1000.0,
        )
        controller.update(
            "stream",
            "👩‍⚕️ Размер 45 мм",
            true,
            1001.0,
        )
        val block = controller.blocks.single()
        assertEquals(
            " 45 мм",
            block.content.text.substring(
                block.reveals.single().range,
            ),
        )
        controller.update(
            "stream",
            "",
            false,
            1002.0,
        )
        assertTrue(
            controller.blocks.isEmpty(),
        )
        assertNull(
            controller.animationEnd,
        )
    }
}
