package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScreenInsetsInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun emptyBottomKeepsOnlyTheSystemInsetAndActionUpdatesTheMeasuredInset() {
        val isActionVisible =
            mutableStateOf(
                false,
            )
        var inset = 0.dp
        var navigationInset = 0.dp
        compose.setContent {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val navigation =
                WindowInsets.navigationBars.getBottom(
                    density,
                )
            SideEffect {
                navigationInset =
                    with(
                        density,
                    ) {
                        navigation.toDp()
                    }
            }
            DThemeWrapperModifier {
                DScreen(
                    content = { _, bottomInset ->
                        SideEffect { inset = bottomInset }
                        DText(
                            "Content",
                        )
                    },
                    bottom = {
                        if (isActionVisible.value)
                            Box(
                                Modifier.padding(
                                    16.dp,
                                ),
                            ) {
                                DButton(
                                    title = "Continue",
                                    action = {},
                                    accessibilityIdentifier =
                                        "test.action",
                                )
                            }
                    },
                )
            }
        }
        compose.runOnIdle {
            assertEquals(
                navigationInset,
                inset,
            )
            isActionVisible.value = true
        }
        compose
            .onNodeWithTag(
                "test.action",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(
                inset > 32.dp,
            )
            isActionVisible.value = false
        }
        compose
            .onNodeWithTag(
                "test.action",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                navigationInset,
                inset,
            )
        }
    }

    @Test
    fun sheetHasExternalSpacingAndClipsAllFourCorners() {
        var spacing = 0
        compose.setContent {
            DThemeWrapperModifier {
                val density = androidx.compose.ui.platform.LocalDensity.current
                val theme = DTheme.current
                SideEffect {
                    spacing =
                        with(
                            density,
                        ) {
                            theme.size.s8.roundToPx()
                        }
                }
                DBottomSheet(
                    title = "Report",
                    onDismiss = {},
                    content = { _, _ -> },
                    accessibilityIdentifier = "test.sheet",
                )
            }
        }
        val bounds =
            compose
                .onNodeWithTag(
                    "test.sheet",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        instrumentation.uiAutomation.waitForIdle(
            100,
            5000,
        )
        var renderedImage: Bitmap? = null
        compose.waitUntil(
            5000,
        ) {
            val image = RegressionCapture.screenshot()
            val isSurfaceRendered =
                listOf(
                        bounds.top.toInt() + 2,
                        bounds.bottom.toInt() - 3,
                    )
                    .all { y ->
                        image.getPixel(
                            2,
                            y,
                        ) !=
                            image.getPixel(
                                image.width / 2,
                                y,
                            )
                    }
            if (isSurfaceRendered) renderedImage = image else image.recycle()
            isSurfaceRendered
        }
        val screenshot =
            requireNotNull(
                renderedImage,
            )
        try {
            assertEquals(
                spacing.toFloat(),
                bounds.left,
                1f,
            )
            assertEquals(
                (screenshot.width - spacing).toFloat(),
                bounds.right,
                1f,
            )
            assertEquals(
                (screenshot.height - spacing).toFloat(),
                bounds.bottom,
                1f,
            )
            for (y in
                listOf(
                    bounds.top.toInt() + 2,
                    bounds.bottom.toInt() - 3,
                )) {
                val outside =
                    screenshot.getPixel(
                        2,
                        y,
                    )
                assertNotEquals(
                    "Sheet surface is missing",
                    outside,
                    screenshot.getPixel(
                        screenshot.width / 2,
                        y,
                    ),
                )
                for (x in
                    listOf(
                        bounds.left.toInt() + 2,
                        bounds.right.toInt() - 3,
                    )) {
                    assertEquals(
                        "Unclipped sheet corner at $x,$y",
                        outside,
                        screenshot.getPixel(
                            x,
                            y,
                        ),
                    )
                }
            }
        } finally {
            screenshot.recycle()
        }
    }

    @Test
    fun fullHeightSheetKeepsTheCloseControlBelowTheStatusBar() {
        var statusBarHeight = 0
        compose.setContent {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val top =
                WindowInsets.statusBars.getTop(
                    density,
                )
            SideEffect { statusBarHeight = top }
            DThemeWrapperModifier {
                DBottomSheet(
                    type = DBottomSheetType.blur,
                    title = "Report",
                    fraction = 1.0,
                    onDismiss = {},
                    content = { toolbar, _ ->
                        DText(
                            "Content",
                            modifier =
                                Modifier.padding(
                                    top = toolbar,
                                ),
                        )
                    },
                )
            }
        }
        val close =
            compose
                .onNodeWithTag(
                    "bottomSheet.close",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        assertTrue(
            "Close button overlaps the status bar: $close, inset=$statusBarHeight",
            close.top >= statusBarHeight,
        )
        compose
            .onNodeWithText(
                "Content",
            )
            .assertIsDisplayed()
    }
}
