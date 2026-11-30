package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.medical.doglyad.ai.module.history.HistoryPreview06
import com.medical.doglyad.ai.module.photoview.PhotoViewPreview02
import com.medical.doglyad.ai.module.reportreceived.ReportReceivedPreview01
import com.medical.doglyad.ai.module.selectultrasoundexaminationtype.SelectUltrasoundExaminationTypePreview03
import com.medical.doglyad.ai.module.settingsai.SettingsAIPreview01
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PresentationParityInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun historyHeaderPinsWhileReportsScrollBelowIt() {
        compose.setContent { HistoryPreview06() }
        assertPinned(
            "history.list",
            1,
        )
    }

    @Test
    fun examinationSectionPinsBelowTheSheetToolbar() {
        compose.setContent { SelectUltrasoundExaminationTypePreview03() }
        assertPinned(
            "examinationType.list",
            1,
        )
    }

    @Test
    fun settingsSectionPinsBelowTheScreenToolbar() {
        compose.setContent { SettingsAIPreview01() }
        assertPinned(
            "settingsAI.list",
            1,
        )
    }

    @Test
    fun photoControlsWrapTheirContentAboveTheNavigationBar() {
        compose.setContent { PhotoViewPreview02() }
        val controls =
            compose
                .onNodeWithTag(
                    "photoView.controls",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue(
            controls.width < screen.width - 80,
        )
        assertTrue(
            controls.bottom < screen.bottom - 60,
        )
        compose
            .onNodeWithTag(
                "photoView.remarksVisible",
            )
            .assertIsEnabled()
            .performClick()
            .assertIsOff()
    }

    @Test
    fun maximumSheetLeavesItsUpperEdgeBelowTheStatusBar() {
        compose.setContent { ReportReceivedPreview01() }
        val sheet =
            compose
                .onNodeWithTag(
                    "reportReceived.screen",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        assertTrue(
            "Expanded sheet must retain a top inset",
            sheet.top > 50,
        )
        compose
            .onNodeWithTag(
                "reportReceived.generating",
            )
            .assertIsDisplayed()
    }

    @Test
    fun offToggleRemainsEnabledAndRespondsToTap() {
        var value by
            mutableStateOf(
                false,
            )
        compose.setContent {
            DThemeWrapperModifier {
                DToggle(
                    "",
                    value,
                    { value = it },
                    accessibilityIdentifier = "toggle",
                )
            }
        }
        compose
            .onNodeWithTag(
                "toggle",
            )
            .assertIsOff()
            .assertIsEnabled()
        compose.waitUntil(
            5000,
        ) {
            toggleThumbWidth() > 0
        }
        val offThumbWidth = toggleThumbWidth()
        compose
            .onNodeWithTag(
                "toggle",
            )
            .performClick()
            .assertIsOn()
        assertTrue(
            value,
        )
        compose.waitUntil(
            5000,
        ) {
            kotlin.math.abs(
                toggleThumbWidth() - offThumbWidth,
            ) <= 2
        }
        assertEquals(
            offThumbWidth.toFloat(),
            toggleThumbWidth().toFloat(),
            2f,
        )
    }

    private fun toggleThumbWidth(): Int {
        val pixels =
            compose
                .onNodeWithTag(
                    "toggle",
                )
                .captureToImage()
                .toPixelMap()
        var width = 0
        var longest = 0
        for (x in 0 until pixels.width) {
            val color = pixels[x, pixels.height / 2]
            width =
                if (color.red > .9f && color.green > .9f && color.blue > .9f && color.alpha > .9f)
                    width + 1
                else 0
            longest =
                maxOf(
                    longest,
                    width,
                )
        }
        return longest
    }

    private fun assertPinned(
        listTag: String,
        index: Int,
    ) {
        val list =
            compose.onNodeWithTag(
                listTag,
                useUnmergedTree = true,
            )
        val header =
            compose
                .onAllNodes(
                    hasTestTagPrefix(
                        "sectionHeader.",
                    ),
                    useUnmergedTree = true,
                )
                .fetchSemanticsNodes()
                .minBy { it.boundsInRoot.top }
        val tag = header.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag]
        list.performScrollToIndex(
            index,
        )
        val first =
            compose
                .onNodeWithTag(
                    tag,
                    useUnmergedTree = true,
                )
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot
        list.performTouchInput {
            swipeUp(
                startY = centerY,
                endY = centerY - 80f,
                durationMillis = 500,
            )
        }
        val second =
            compose
                .onNodeWithTag(
                    tag,
                    useUnmergedTree = true,
                )
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot
        assertEquals(
            first.top,
            second.top,
            2f,
        )
        assertTrue(
            second.top >=
                list.fetchSemanticsNode().boundsInRoot.top -
                    2f,
        )
    }

    private fun hasTestTagPrefix(
        prefix: String,
    ) =
        SemanticsMatcher(
            "tag prefix $prefix",
        ) {
            it.config
                .getOrElse(
                    androidx.compose.ui.semantics.SemanticsProperties
                        .TestTag,
                ) {
                    ""
                }
                .startsWith(
                    prefix,
                )
        }
}
