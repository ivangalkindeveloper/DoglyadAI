package com.medical.doglyad.ai.tests

import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class StretchyHeaderInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun pullingTheTopExpandsOnlyTheHeaderAndReleaseRestoresContentPosition() {
        compose.setContent {
            DThemeWrapperModifier {
                DScrollVStack(
                    spacing = 0.dp,
                    content = {
                        DStretchyHeader(
                            120.dp,
                            content = {
                                DShimmerPlaceholder(
                                    modifier =
                                        Modifier
                                            .fillMaxSize(),
                                    accessibilityIdentifier =
                                        "stretch.image",
                                )
                            },
                        )
                        DText(
                            "After header",
                            accessibilityIdentifier =
                                "stretch.after",
                        )
                        repeat(
                            40,
                        ) {
                            DText(
                                "Row $it",
                            )
                        }
                    },
                    accessibilityIdentifier =
                        "stretch.scroll",
                )
            }
        }
        val initialImage =
            compose
                .onNodeWithTag(
                    "stretch.image",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        val initialText =
            compose
                .onNodeWithTag(
                    "stretch.after",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        compose
            .onNodeWithTag(
                "stretch.scroll",
            )
            .performTouchInput {
                down(
                    center,
                )
                moveBy(
                    Offset(
                        0f,
                        180f,
                    ),
                )
            }
        compose.waitForIdle()
        val stretchedImage =
            compose
                .onNodeWithTag(
                    "stretch.image",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        val stretchedText =
            compose
                .onNodeWithTag(
                    "stretch.after",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        assertTrue(
            stretchedImage.height > initialImage.height + 20f,
        )
        assertTrue(
            stretchedText.top > initialText.top + 20f,
        )
        assertEquals(
            stretchedImage.bottom,
            stretchedText.top,
            2f,
        )
        compose
            .onNodeWithTag(
                "stretch.scroll",
            )
            .performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(
            initialText.top,
            compose
                .onNodeWithTag(
                    "stretch.after",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .top,
            2f,
        )
    }
}
