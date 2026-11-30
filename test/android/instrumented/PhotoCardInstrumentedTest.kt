package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PhotoCardInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun photoUsesCardCornersAndCenterCropWithoutChangingBadgeInsets() {
        val bitmap =
            Bitmap.createBitmap(
                192,
                64,
                Bitmap.Config.ARGB_8888,
            )
        bitmap.eraseColor(
            android.graphics.Color.BLUE,
        )
        for (x in 64 until 128) for (y in 0 until 64) bitmap
            .setPixel(
                x,
                y,
                android.graphics.Color.RED,
            )
        var taps = 0
        compose.setContent {
            DThemeWrapperModifier {
                Column(
                    Modifier.background(
                            Color.White,
                        )
                        .testTag(
                            "photos",
                        ),
                ) {
                    DPhotoCard(
                        image = bitmap.asImageBitmap(),
                        onTap = { taps++ },
                        accessibilityIdentifier = "plain",
                    )
                    DPhotoCard(
                        image = bitmap.asImageBitmap(),
                        configuration =
                            DPhotoCardConfiguration(
                                badge =
                                    DPhotoCardConfiguration.Badge
                                        .Warning,
                            ),
                        accessibilityIdentifier = "badged",
                    )
                }
            }
        }
        val plain =
            compose.onNodeWithTag(
                "plain",
            )
        val badged =
            compose.onNodeWithTag(
                "badged",
            )
        plain
            .assertWidthIsEqualTo(
                64.dp,
            )
            .assertHeightIsEqualTo(
                64.dp,
            )
            .performClick()
        assertEquals(
            1,
            taps,
        )
        val first = plain.fetchSemanticsNode().boundsInRoot
        val second = badged.fetchSemanticsNode().boundsInRoot
        val pixels =
            compose
                .onNodeWithTag(
                    "photos",
                )
                .captureToImage()
                .toPixelMap()
        val bounds =
            compose
                .onNodeWithTag(
                    "photos",
                )
                .fetchSemanticsNode()
                .boundsInRoot
        val scale = first.width / 64f
        assertEquals(
            8f * scale,
            second.top - first.bottom,
            1f,
        )
        assertEquals(
            first.width,
            second.width,
            1f,
        )
        for (photo in
            listOf(
                first,
                second,
            )) {
            fun pixel(
                x: Int,
                y: Int,
            ): Color =
                pixels[
                    (photo.left - bounds.left + x * scale).toInt(),
                    (photo.top - bounds.top + y * scale).toInt()]
            assertTrue(
                "Corner must expose the background",
                pixel(
                        4,
                        4,
                    )
                    .blue > .9f,
            )
            assertTrue(
                "Card's 20 dp curve must contain the inner diagonal",
                pixel(
                        8,
                        8,
                    )
                    .red > .9f &&
                    pixel(
                            8,
                            8,
                        )
                        .blue < .1f,
            )
            assertTrue(
                "Image must fill and crop from the center",
                pixel(
                        2,
                        32,
                    )
                    .red > .9f &&
                    pixel(
                            62,
                            32,
                        )
                        .red > .9f,
            )
        }
    }
}
