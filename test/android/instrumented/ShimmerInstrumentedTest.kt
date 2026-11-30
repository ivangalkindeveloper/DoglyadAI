package com.medical.doglyad.ai.tests

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.dShimmer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ShimmerInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val fill =
        Color(
            .2f,
            .4f,
            .6f,
        )

    @Test
    fun overlayWaitsBeforeAnimatingAndClipsOnlyItsHighlightToTheRequestedRadius() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(
                Modifier.size(
                        120.dp,
                    )
                    .background(
                        Color.White,
                    ),
            ) {
                Box(
                    Modifier.size(
                            100.dp,
                        )
                        .testTag(
                            "surface",
                        )
                        .dShimmer(
                            cornerRadius = 50.dp,
                        )
                        .background(
                            fill,
                        ),
                )
            }
        }
        compose.waitForIdle()
        val initial =
            compose
                .onNodeWithTag(
                    "surface",
                )
                .captureToImage()
                .toPixelMap()
        compose.mainClock.advanceTimeBy(
            1800,
        )
        val waiting =
            compose
                .onNodeWithTag(
                    "surface",
                )
                .captureToImage()
                .toPixelMap()
        val x = initial.width / 2
        val y = initial.height / 2
        assertEquals(
            initial[x, y].red,
            waiting[x, y].red,
            .015f,
        )
        compose.mainClock.advanceTimeBy(
            1370,
        )
        val highlighted =
            compose
                .onNodeWithTag(
                    "surface",
                )
                .captureToImage()
                .toPixelMap()
        assertTrue(
            highlighted[x, y].red > initial[x, y].red + .05f,
        )
        assertEquals(
            initial[1, 1].red,
            highlighted[1, 1].red,
            .015f,
        )
        assertEquals(
            initial[1, 1].blue,
            highlighted[1, 1].blue,
            .015f,
        )
    }

    @Test
    fun maskingChangesOnlyContentOpacityAndLeavesTransparentAreasAndSiblingsIntact() {
        compose.mainClock.autoAdvance = false
        var isShimmering by
            mutableStateOf(
                true,
            )
        compose.setContent {
            Row(
                Modifier.background(
                        Color.White,
                    )
                    .testTag(
                        "row",
                    ),
            ) {
                Canvas(
                    Modifier.size(
                            100.dp,
                        )
                        .dShimmer(
                            isShimmering,
                            cornerRadius = 0.dp,
                            isContentMasked = true,
                        ),
                ) {
                    drawRect(
                        fill,
                        topLeft =
                            Offset(
                                size.width / 4,
                                size.height / 4,
                            ),
                        size =
                            Size(
                                size.width / 2,
                                size.height / 2,
                            ),
                    )
                }
                Box(
                    Modifier.size(
                            100.dp,
                        )
                        .background(
                            Color.Green,
                        ),
                )
            }
        }
        compose.waitForIdle()
        val masked =
            compose
                .onNodeWithTag(
                    "row",
                )
                .captureToImage()
                .toPixelMap()
        val x = masked.width / 4
        val y = masked.height / 2
        assertEquals(
            Color.White,
            masked[1, 1],
        )
        assertEquals(
            Color.Green,
            masked[masked.width * 3 / 4, y],
        )
        compose.runOnIdle { isShimmering = false }
        compose.mainClock.advanceTimeByFrame()
        val original =
            compose
                .onNodeWithTag(
                    "row",
                )
                .captureToImage()
                .toPixelMap()
        assertTrue(
            masked[x, y].red > original[x, y].red + .05f,
        )
        assertEquals(
            fill.red,
            original[x, y].red,
            .015f,
        )
        assertEquals(
            Color.White,
            original[1, 1],
        )
        assertEquals(
            Color.Green,
            original[original.width * 3 / 4, y],
        )
    }
}
