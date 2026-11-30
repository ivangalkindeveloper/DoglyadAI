package com.medical.doglyad.ai.tests

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.ExpandableContentView
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ExpandableContentInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val longText =
        List(
                18,
            ) {
                "Paragraph $it: a measured line of clinical text."
            }
            .joinToString(
                "\n",
            )

    @Test
    fun expansionAndCollapseUseActualContentAndNewTextResetsTheExpandedState() {
        val fixture =
            ModulePreviewFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        val text =
            mutableStateOf(
                longText,
            )
        compose.setContent {
            DThemeWrapperModifier {
                CompositionLocalProvider(
                    LocalL10N provides fixture.l10n,
                ) {
                    Box(
                        Modifier.width(
                                240.dp,
                            )
                            .testTag(
                                "expandable",
                            ),
                    ) {
                        ExpandableContentView(
                            text.value,
                            DTheme.current.color
                                .grayscaleBackground,
                            3,
                            onTapContent = null,
                            content = {
                                DText(
                                    text.value,
                                )
                            },
                        )
                    }
                }
            }
        }
        val collapsed =
            compose
                .onNodeWithTag(
                    "expandable",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .height
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .assertExists()
        val expanded =
            compose
                .onNodeWithTag(
                    "expandable",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .height
        assertTrue(
            expanded > collapsed * 2,
        )
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .performClick()
        assertTrue(
            compose
                .onNodeWithTag(
                    "expandable",
                )
                .fetchSemanticsNode()
                .boundsInRoot
                .height <= collapsed + 1,
        )
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .performClick()
        compose.runOnIdle { text.value = "Short replacement" }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .assertDoesNotExist()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .assertDoesNotExist()
        compose
            .onNodeWithText(
                "Short replacement",
            )
            .assertIsDisplayed()
    }

    @Test
    fun contentAndExpansionRespectIndependentDisabledInput() {
        val fixture =
            ModulePreviewFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        val isDisabled =
            mutableStateOf(
                true,
            )
        var taps = 0
        compose.setContent {
            DThemeWrapperModifier {
                CompositionLocalProvider(
                    LocalL10N provides fixture.l10n,
                ) {
                    Box(
                        Modifier.width(
                            240.dp,
                        ),
                    ) {
                        ExpandableContentView(
                            longText,
                            DTheme.current.color
                                .grayscaleBackground,
                            2,
                            onTapContent = { taps++ },
                            content = {
                                DText(
                                    longText,
                                    accessibilityIdentifier =
                                        "expandable.body",
                                )
                            },
                            isDisabled = isDisabled.value,
                        )
                    }
                }
            }
        }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .assertIsNotEnabled()
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                0,
                taps,
            )
            isDisabled.value = false
        }
        compose
            .onNodeWithTag(
                "expandable.body",
                useUnmergedTree = true,
            )
            .performClick()
        compose.runOnIdle {
            assertEquals(
                1,
                taps,
            )
        }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .assertExists()
    }

    @Test
    fun widthChangesRecomputeOverflowAndMarkdownUsesItsFullMeasuredHeight() {
        val fixture =
            ModulePreviewFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        val width =
            mutableStateOf(
                110.dp,
            )
        val text = "**Clinical finding:** normal contour and homogeneous structure."
        compose.setContent {
            DThemeWrapperModifier {
                CompositionLocalProvider(
                    LocalL10N provides fixture.l10n,
                ) {
                    Box(
                        Modifier.width(
                                width.value,
                            )
                            .testTag(
                                "expandable",
                            ),
                    ) {
                        ExpandableContentView(
                            text,
                            DTheme.current.color
                                .grayscaleBackground,
                            3,
                            onTapContent = null,
                            content = {
                                DMarkdown(
                                    text,
                                )
                            },
                        )
                    }
                }
            }
        }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .assertIsDisplayed()
        compose.runOnIdle { width.value = 390.dp }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonExpand],
            )
            .assertDoesNotExist()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.buttonCollapse],
            )
            .assertDoesNotExist()
    }
}
