package com.medical.doglyad.ai.tests

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.medical.doglyad.ai.module.photoview.PhotoViewImageTransform
import org.junit.Assert.*
import org.junit.Test

class PhotoViewImageTransformTest constructor() {
    @Test
    fun zoomKeepsTheTouchedImagePointUnderTheFinger() {
        val center =
            Offset(
                200f,
                400f,
            )
        val size =
            Size(
                300f,
                400f,
            )
        val point =
            Offset(
                .2f,
                .3f,
            )
        val initial = PhotoViewImageTransform()
        val anchor =
            initial.position(
                point,
                size,
                center,
            )
        val zoomed =
            initial.zoomed(
                2.5f,
                anchor,
                center,
            )
        assertEquals(
            anchor.x,
            zoomed
                .position(
                    point,
                    size,
                    center,
                )
                .x,
            .001f,
        )
        assertEquals(
            anchor.y,
            zoomed
                .position(
                    point,
                    size,
                    center,
                )
                .y,
            .001f,
        )
    }

    @Test
    fun panningCannotMoveAnEnlargedImageBeyondItsViewportEdges() {
        val result =
            PhotoViewImageTransform(
                    3f,
                    Offset(
                        9999f,
                        -9999f,
                    ),
                )
                .constrained(
                    Size(
                        300f,
                        400f,
                    ),
                    Size(
                        400f,
                        800f,
                    ),
                    Offset(
                        200f,
                        450f,
                    ),
                )
        assertEquals(
            Offset(
                250f,
                -250f,
            ),
            result.offset,
        )
    }

    @Test
    fun smallerImagesStayCenteredAndReturningToOneResetsOffsets() {
        assertEquals(
            Offset.Zero,
            PhotoViewImageTransform(
                    2f,
                    Offset(
                        50f,
                        -50f,
                    ),
                )
                .constrained(
                    Size(
                        100f,
                        100f,
                    ),
                    Size(
                        400f,
                        800f,
                    ),
                    Offset(
                        200f,
                        400f,
                    ),
                )
                .offset,
        )
        assertEquals(
            PhotoViewImageTransform(),
            PhotoViewImageTransform(
                    1f,
                    Offset(
                        50f,
                        -50f,
                    ),
                )
                .constrained(
                    Size(
                        300f,
                        600f,
                    ),
                    Size(
                        400f,
                        800f,
                    ),
                    Offset(
                        200f,
                        400f,
                    ),
                ),
        )
    }

    @Test
    fun zoomLimitsMatchBothNativeClients() {
        val transform = PhotoViewImageTransform()
        assertEquals(
            5f,
            transform
                .zoomed(
                    100f,
                    Offset.Zero,
                    Offset.Zero,
                )
                .scale,
        )
        assertEquals(
            1f,
            transform
                .zoomed(
                    .1f,
                    Offset.Zero,
                    Offset.Zero,
                )
                .scale,
        )
    }
}
