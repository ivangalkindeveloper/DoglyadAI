package com.medical.doglyad.ai.camera

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import kotlin.math.ceil
import kotlin.math.floor

object DCameraPhotoCrop {
    fun crop(
        image: Bitmap,
        region: DCameraCropRegion,
    ): Bitmap? {
        if (
            region.normalizedRect(
                Size(
                    image.width.toFloat(),
                    image.height.toFloat(),
                ),
            ) == null
        )
            return null

        val scale =
            maxOf(
                region.previewSize.width.toDouble() /
                    image.width,
                region.previewSize.height.toDouble() /
                    image.height,
            )
        val offsetX = (image.width * scale - region.previewSize.width) / 2
        val offsetY = (image.height * scale - region.previewSize.height) / 2
        val left =
            floor(
                    (region.rect.left + offsetX) / scale,
                )
                .toInt()
                .coerceIn(
                    0,
                    image.width,
                )
        val top =
            floor(
                    (region.rect.top + offsetY) / scale,
                )
                .toInt()
                .coerceIn(
                    0,
                    image.height,
                )
        val right =
            ceil(
                    (region.rect.right + offsetX) / scale,
                )
                .toInt()
                .coerceIn(
                    0,
                    image.width,
                )
        val bottom =
            ceil(
                    (region.rect.bottom + offsetY) / scale,
                )
                .toInt()
                .coerceIn(
                    0,
                    image.height,
                )
        if (right <= left || bottom <= top) return null
        return Bitmap.createBitmap(
            image,
            left,
            top,
            right - left,
            bottom - top,
        )
    }
}
