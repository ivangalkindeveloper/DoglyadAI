package com.medical.doglyad.ai.tests

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.medical.doglyad.ai.camera.DCameraCropRegion
import org.junit.Assert.*
import org.junit.Test

class CameraCropRegionTest constructor() {
    @Test
    fun portraitPreviewMapsItsCenterFrameIntoTheLandscapeSensor() {
        val region =
            DCameraCropRegion(
                Rect(
                    0f,
                    200f,
                    300f,
                    400f,
                ),
                Size(
                    300f,
                    600f,
                ),
            )
        val rect =
            requireNotNull(
                region.normalizedRect(
                    Size(
                        1200f,
                        800f,
                    ),
                ),
            )
        assertEquals(
            1f / 3f,
            rect.left,
            .00001f,
        )
        assertEquals(
            1f / 3f,
            rect.top,
            .00001f,
        )
        assertEquals(
            1f / 3f,
            rect.width,
            .00001f,
        )
        assertEquals(
            1f / 3f,
            rect.height,
            .00001f,
        )
    }

    @Test
    fun widePreviewClipsTopAndBottomOfAPortraitImage() {
        val rect =
            requireNotNull(
                DCameraCropRegion(
                        Rect(
                            0f,
                            0f,
                            600f,
                            300f,
                        ),
                        Size(
                            600f,
                            300f,
                        ),
                    )
                    .normalizedRect(
                        Size(
                            800f,
                            1200f,
                        ),
                    ),
            )
        assertEquals(
            0f,
            rect.left,
            0f,
        )
        assertEquals(
            1f,
            rect.width,
            0f,
        )
        assertEquals(
            1f / 3f,
            rect.top,
            .00001f,
        )
        assertEquals(
            1f / 3f,
            rect.height,
            .00001f,
        )
    }

    @Test
    fun matchingAspectRatioUsesTheExactPreviewCoordinates() {
        val rect =
            DCameraCropRegion(
                    Rect(
                        30f,
                        20f,
                        180f,
                        120f,
                    ),
                    Size(
                        300f,
                        200f,
                    ),
                )
                .normalizedRect(
                    Size(
                        1200f,
                        800f,
                    ),
                )
        assertEquals(
            Rect(
                .1f,
                .1f,
                .6f,
                .6f,
            ),
            rect,
        )
    }

    @Test
    fun invalidAndUnmeasuredFramesCannotCapture() {
        val size =
            Size(
                300f,
                200f,
            )
        listOf(
                Rect.Zero,
                Rect(
                    -1f,
                    0f,
                    300f,
                    200f,
                ),
                Rect(
                    0f,
                    0f,
                    301f,
                    200f,
                ),
                Rect(
                    0f,
                    0f,
                    Float.NaN,
                    200f,
                ),
                Rect(
                    0f,
                    0f,
                    Float.POSITIVE_INFINITY,
                    200f,
                ),
            )
            .forEach {
                assertNull(
                    DCameraCropRegion(
                            it,
                            size,
                        )
                        .normalizedRect(
                            size,
                        ),
                )
            }
        assertNull(
            DCameraCropRegion(
                    Rect(
                        0f,
                        0f,
                        300f,
                        200f,
                    ),
                    Size.Zero,
                )
                .normalizedRect(
                    size,
                ),
        )
        assertNull(
            DCameraCropRegion(
                    Rect(
                        0f,
                        0f,
                        300f,
                        200f,
                    ),
                    size,
                )
                .normalizedRect(
                    Size.Zero,
                ),
        )
    }
}
