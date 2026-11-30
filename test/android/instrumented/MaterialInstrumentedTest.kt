package com.medical.doglyad.ai.tests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MaterialInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun screenPanelsBlurAndTrackTheActualContent() {
        verifyPanels(
            isSheet = false,
        )
    }

    @Test
    fun sheetPanelsBlurAndTrackTheActualContent() {
        verifyPanels(
            isSheet = true,
        )
    }

    @Test
    fun blurSheetSamplesTheUnderlyingScreenAcrossWindows() {
        val isReversed =
            mutableStateOf(
                false,
            )
        compose.setContent {
            DThemeWrapperModifier {
                DScreen(
                    content = { _, _ ->
                        Row(
                            Modifier.fillMaxSize(),
                        ) {
                            Box(
                                Modifier.weight(
                                        1f,
                                    )
                                    .fillMaxHeight()
                                    .background(
                                        if (isReversed.value) Color.Blue
                                        else Color.Red,
                                    ),
                            )
                            Box(
                                Modifier.weight(
                                        1f,
                                    )
                                    .fillMaxHeight()
                                    .background(
                                        if (isReversed.value) Color.Red
                                        else Color.Blue,
                                    ),
                            )
                        }
                    },
                )
                DBottomSheet(
                    type = DBottomSheetType.blur,
                    title = " ",
                    fraction = .7,
                    onDismiss = {},
                    content = { _, _ ->
                        Box(
                            Modifier.fillMaxSize(),
                        )
                    },
                    accessibilityIdentifier =
                        "material.sheet",
                )
            }
        }
        val bounds =
            compose
                .onNodeWithTag(
                    "material.sheet",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        val y = bounds.center.y.toInt()
        compose.waitUntil(
            5000,
        ) {
            samples(
                    bounds.left,
                    bounds.width,
                    y,
                )
                .let { it[0].red > it[2].red + .05f }
        }
        compose.runOnIdle { isReversed.value = true }
        compose.waitUntil(
            5000,
        ) {
            samples(
                    bounds.left,
                    bounds.width,
                    y,
                )
                .let { it[2].red > it[0].red + .05f }
        }
    }

    @Test
    fun nestedSheetPanelsSampleTheRenderedSheetMaterial() {
        verifyNestedPanels(
            isContentOpaque = false,
        )
    }

    @Test
    fun opaqueCameraContentSuppliesTheSheetPanelBackdrop() {
        verifyNestedPanels(
            isContentOpaque = true,
        )
    }

    @Test
    fun isolatedBlurSheetKeepsMaterialInsideItsVisibleBounds() {
        compose.setContent {
            DThemeWrapperModifier {
                DBottomSheet(
                    type = DBottomSheetType.blur,
                    title = " ",
                    fraction = .45,
                    onDismiss = {},
                    content = { _, _ ->
                        Box(
                            Modifier.fillMaxSize(),
                        )
                    },
                    bottom = {
                        DButton(
                            title = "Back",
                            action = {},
                            accessibilityIdentifier =
                                "material.back",
                        )
                    },
                    accessibilityIdentifier =
                        "material.isolatedSheet",
                )
            }
        }
        compose.waitUntil(
            5000,
        ) {
            compose
                .onNodeWithTag(
                    "material.back",
                )
                .isDisplayed()
        }
        compose
            .onNodeWithTag(
                "material.back",
            )
            .assertIsEnabled()
        val bounds =
            compose
                .onNodeWithTag(
                    "material.isolatedSheet",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        assertTrue(
            bounds.top > bounds.height,
        )
        compose.waitUntil(
            5000,
        ) {
            val inside =
                samples(
                    bounds.left,
                    bounds.width,
                    bounds.center.y.toInt(),
                )[1]
            val above =
                samples(
                    bounds.left,
                    bounds.width,
                    (bounds.top / 2).toInt(),
                )[1]
            inside.red >= .15f && inside.red <= .25f && above.red > inside.red + .25f
        }
    }

    private fun verifyNestedPanels(
        isContentOpaque: Boolean,
    ) {
        val isLight =
            mutableStateOf(
                true,
            )
        var toolbarHeight = 0f
        var bottomHeight = 0f
        compose.setContent {
            val density = LocalDensity.current
            DThemeWrapperModifier {
                DScreen(
                    content = { _, _ ->
                        Box(
                            Modifier.fillMaxSize()
                                .background(
                                    if (isLight.value) Color.White
                                    else Color.Black,
                                ),
                        )
                    },
                )
                DBottomSheet(
                    type = DBottomSheetType.blur,
                    title = " ",
                    fraction = .7,
                    onDismiss = {},
                    content = { toolbar, bottom ->
                        SideEffect {
                            toolbarHeight =
                                with(
                                    density,
                                ) {
                                    toolbar.toPx()
                                }
                            bottomHeight =
                                with(
                                    density,
                                ) {
                                    bottom.toPx()
                                }
                        }
                        Box(
                            Modifier.fillMaxSize()
                                .background(
                                    if (isContentOpaque) Color.Black
                                    else Color.Transparent,
                                ),
                        )
                    },
                    bottom = {
                        Box(
                            Modifier.fillMaxWidth()
                                .height(
                                    80.dp,
                                ),
                        )
                    },
                    accessibilityIdentifier =
                        "material.nestedSheet",
                )
            }
        }
        val bounds =
            compose
                .onNodeWithTag(
                    "material.nestedSheet",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        for (light in
            if (isContentOpaque)
                listOf(
                    false,
                )
            else
                listOf(
                    true,
                    false,
                )) {
            compose.runOnIdle { isLight.value = light }
            compose.waitUntil(
                5000,
            ) {
                val body =
                    samples(
                            bounds.left,
                            bounds.width,
                            bounds.center.y.toInt(),
                        )[0]
                        .red
                val header =
                    samples(
                            bounds.left,
                            bounds.width,
                            (bounds.top + toolbarHeight / 2)
                                .toInt(),
                        )[0]
                        .red
                val footer =
                    samples(
                            bounds.left,
                            bounds.width,
                            (bounds.bottom - bottomHeight / 2)
                                .toInt(),
                        )[0]
                        .red
                val expectedBody = if (isContentOpaque) 0f else if (light) 71f / 255 else 45f / 255
                val expectedPanel =
                    if (isContentOpaque) 32f / 255 else if (light) 68f / 255 else 54f / 255
                kotlin.math.abs(
                    body - expectedBody,
                ) < .025f &&
                    kotlin.math.abs(
                        header - expectedPanel,
                    ) < .025f &&
                    kotlin.math.abs(
                        footer - expectedPanel,
                    ) < .025f
            }
        }
    }

    private fun verifyPanels(
        isSheet: Boolean,
    ) {
        val isReversed =
            mutableStateOf(
                false,
            )
        var toolbarHeight = 0f
        var bottomHeight = 0f
        compose.setContent {
            val density = LocalDensity.current
            val content:
                @Composable
                (androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp) -> Unit =
                { toolbar, bottom ->
                    SideEffect {
                        toolbarHeight =
                            with(
                                density,
                            ) {
                                toolbar.toPx()
                            }
                        bottomHeight =
                            with(
                                density,
                            ) {
                                bottom.toPx()
                            }
                    }
                    Row(
                        Modifier.fillMaxSize(),
                    ) {
                        Box(
                            Modifier.weight(
                                    1f,
                                )
                                .fillMaxHeight()
                                .background(
                                    if (isReversed.value) Color.Blue
                                    else Color.Red,
                                ),
                        )
                        Box(
                            Modifier.weight(
                                    1f,
                                )
                                .fillMaxHeight()
                                .background(
                                    if (isReversed.value) Color.Red
                                    else Color.Blue,
                                ),
                        )
                    }
                }
            DThemeWrapperModifier {
                if (isSheet) {
                    DBottomSheet(
                        title = " ",
                        fraction = .8,
                        onDismiss = {},
                        content = content,
                        bottom = {
                            Box(
                                Modifier.fillMaxWidth()
                                    .height(
                                        80.dp,
                                    ),
                            )
                        },
                        accessibilityIdentifier =
                            "material.surface",
                    )
                } else {
                    DScreen(
                        title = " ",
                        content = content,
                        bottom = {
                            Box(
                                Modifier.fillMaxWidth()
                                    .height(
                                        80.dp,
                                    ),
                            )
                        },
                        accessibilityIdentifier =
                            "material.surface",
                    )
                }
            }
        }
        val bounds =
            compose
                .onNodeWithTag(
                    "material.surface",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        val positions =
            listOf(
                (bounds.top + toolbarHeight / 2).toInt(),
                (bounds.bottom - bottomHeight / 2).toInt(),
            )
        for (y in positions) {
            compose.waitUntil(
                5000,
            ) {
                samples(
                        bounds.left,
                        bounds.width,
                        y,
                    )
                    .let { it[0].red > it[2].red + .1f && it[2].blue > it[0].blue + .1f }
            }
            val colors =
                samples(
                    bounds.left,
                    bounds.width,
                    y,
                )
            assertTrue(
                "Blur must mix the two colors near their boundary",
                colors[1].red > colors[2].red + .05f &&
                    colors[1].blue > colors[0].blue + .05f,
            )
        }
        compose.runOnIdle { isReversed.value = true }
        for (y in positions) {
            compose.waitUntil(
                5000,
            ) {
                samples(
                        bounds.left,
                        bounds.width,
                        y,
                    )
                    .let { it[2].red > it[0].red + .1f && it[0].blue > it[2].blue + .1f }
            }
        }
    }

    private fun samples(
        left: Float,
        width: Float,
        y: Int,
    ): List<Color> {
        val bitmap =
            checkNotNull(
                InstrumentationRegistry.getInstrumentation()
                    .uiAutomation
                    .takeScreenshot(),
            )
        return try {
            listOf(
                    .25f,
                    .5f,
                    .75f,
                )
                .map {
                    Color(
                        bitmap.getPixel(
                            (left + width * it).toInt(),
                            y,
                        ),
                    )
                }
        } finally {
            bitmap.recycle()
        }
    }
}
