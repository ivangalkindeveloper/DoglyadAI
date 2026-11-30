package com.medical.doglyad.ai.tests

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MarkdownInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun streamingOpacityDoesNotChangeTextHeightOrLinkIdentity() {
        val controller = DStreamingMarkdownController()
        controller.update(
            "stream",
            "Контуры ровные.",
            false,
            1000.0,
        )
        val previous = controller.blocks.single()
        controller.update(
            "stream",
            "Контуры ровные. Правая доля: 45 × 16 × 17 мм. Левая доля: 43 × 15 × 16 мм. Перешеек: 3 мм. Эхогенность обычная, структура однородная. [Источник](https://example.com)",
            true,
            1000.0,
        )
        val block = controller.blocks.single()
        val date =
            mutableDoubleStateOf(
                1000.0,
            )
        compose.setContent {
            DThemeWrapperModifier {
                Column(
                    Modifier.width(
                        320.dp,
                    ),
                ) {
                    DStreamingMarkdownBlockView(
                        previous,
                        Double.POSITIVE_INFINITY,
                        Color.Black,
                        accessibilityIdentifier = "previous",
                    )
                    DStreamingMarkdownBlockView(
                        block,
                        date.doubleValue,
                        Color.Black,
                        accessibilityIdentifier = "streaming",
                    )
                }
            }
        }
        val priorHeight =
            compose
                .onNodeWithTag(
                    "previous",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .height
        val first =
            compose
                .onNodeWithTag(
                    "streaming",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .size
        assertTrue(
            first.height > priorHeight,
        )
        compose.runOnIdle { date.doubleValue = 1000.075 }
        assertEquals(
            first,
            compose
                .onNodeWithTag(
                    "streaming",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .size,
        )
        compose.runOnIdle { date.doubleValue = 1000.2 }
        assertEquals(
            first,
            compose
                .onNodeWithTag(
                    "streaming",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .size,
        )
        val hidden =
            DStreamingMarkdownTextRenderer.text(
                block,
                1000.0,
                DColor.light,
                Color.Black,
            )
        val visible =
            DStreamingMarkdownTextRenderer.text(
                block,
                1001.0,
                DColor.light,
                Color.Black,
            )
        assertEquals(
            hidden.text,
            visible.text,
        )
        assertEquals(
            hidden.getLinkAnnotations(
                0,
                hidden.length,
            ),
            visible.getLinkAnnotations(
                0,
                visible.length,
            ),
        )
        assertEquals(
            1,
            visible
                .getLinkAnnotations(
                    0,
                    visible.length,
                )
                .size,
        )
    }

    @Test
    fun inlineImageLoadsAtItsAspectRatioAndKeepsSurroundingStyledText() {
        val context =
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val file =
            java.io.File.createTempFile(
                "markdown-",
                ".png",
                context.cacheDir,
            )
        val bitmap =
            android.graphics.Bitmap.createBitmap(
                80,
                40,
                android.graphics.Bitmap.Config.ARGB_8888,
            )
        bitmap.eraseColor(
            android.graphics.Color.RED,
        )
        file.outputStream().use {
            bitmap.compress(
                android.graphics.Bitmap.CompressFormat.PNG,
                100,
                it,
            )
        }
        bitmap.recycle()
        try {
            compose.setContent {
                DThemeWrapperModifier {
                    Box(
                        Modifier.width(
                            320.dp,
                        ),
                    ) {
                        DMarkdown(
                            "**До ![Снимок](${file.toURI()}) после**",
                        )
                    }
                }
            }
            compose.waitUntil(
                5000,
            ) {
                compose
                    .onAllNodesWithText(
                        "Снимок",
                    )
                    .fetchSemanticsNodes()
                    .isEmpty() &&
                    compose
                        .onAllNodesWithTag(
                            "markdown.image",
                        )
                        .fetchSemanticsNodes()
                        .size == 1
            }
            val image =
                compose
                    .onNodeWithTag(
                        "markdown.image",
                    )
                    .fetchSemanticsNode()
                    .boundsInRoot
            assertTrue(
                image.width > 0 && image.height > 0,
            )
            assertEquals(
                2f,
                image.width / image.height,
                .03f,
            )
            compose
                .onNodeWithText(
                    "До ",
                )
                .assertIsDisplayed()
            compose
                .onNodeWithText(
                    " после",
                )
                .assertIsDisplayed()
            val before =
                compose
                    .onNodeWithText(
                        "До ",
                    )
                    .fetchSemanticsNode()
                    .config[androidx.compose.ui.semantics.SemanticsProperties.Text]
                    .single()
            assertEquals(
                DFontFamily.MontserratSemiBold.fontFamily,
                before.spanStyles.first().item.fontFamily,
            )
        } finally {
            file.delete()
        }
    }

    @Test
    fun blockquoteAndTableHeadersRetainTheirOwnFontsAndIntrinsicColumnWidths() {
        compose.setContent {
            DThemeWrapperModifier {
                Box(
                    Modifier.width(
                        320.dp,
                    ),
                ) {
                    DStreamingMarkdown(
                        "styles",
                        "> Цитата\n\n| № | Исследование |\n| --- | ---: |\n| 1 | Щитовидная железа |",
                        false,
                    )
                }
            }
        }
        val quote =
            compose
                .onNodeWithText(
                    "Цитата",
                )
                .fetchSemanticsNode()
        val header =
            compose
                .onNodeWithText(
                    "Исследование",
                )
                .fetchSemanticsNode()
        val quoteText =
            quote.config[androidx.compose.ui.semantics.SemanticsProperties.Text].single()
        val headerText =
            header.config[androidx.compose.ui.semantics.SemanticsProperties.Text].single()
        assertEquals(
            14f,
            quoteText.spanStyles.first().item.fontSize.value,
        )
        assertEquals(
            androidx.compose.ui.text.font.FontStyle.Italic,
            quoteText.spanStyles.first().item.fontStyle,
        )
        assertEquals(
            14f,
            headerText.spanStyles.first().item.fontSize.value,
        )
        assertEquals(
            DFontFamily.MontserratSemiBold.fontFamily,
            headerText.spanStyles.first().item.fontFamily,
        )
        val number =
            compose
                .onNodeWithText(
                    "№",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        assertTrue(
            header.boundsInRoot.width > number.width,
        )
        assertTrue(
            header.boundsInRoot.left >= number.right,
        )
        val layout = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        compose
            .onNodeWithText(
                "Исследование",
            )
            .performSemanticsAction(
                androidx.compose.ui.semantics.SemanticsActions
                    .GetTextLayoutResult,
            ) {
                it(
                    layout,
                )
            }
        assertEquals(
            androidx.compose.ui.text.style.TextAlign.End,
            layout.single().layoutInput.style.textAlign,
        )
    }

    @Test
    fun completedDocumentDisplaysItsHeadingsListsTableAndTaskContent() {
        compose.setContent {
            DThemeWrapperModifier {
                DStreamingMarkdown(
                    "stream",
                    "### Описание\nКонтуры **ровные**, *чёткие*. Размер `45 мм`.\n\n1. Правая доля\n   - Структура однородная\n2. Левая доля\n\n| Доля | Размер |\n| --- | --- |\n| Правая | 45 мм |\n| Левая | 43 мм |\n\n- [x] Проверено",
                    false,
                )
            }
        }
        compose
            .onNodeWithText(
                "Описание",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                "Структура однородная",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                "43 мм",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                "Проверено",
            )
            .assertIsDisplayed()
    }
}
