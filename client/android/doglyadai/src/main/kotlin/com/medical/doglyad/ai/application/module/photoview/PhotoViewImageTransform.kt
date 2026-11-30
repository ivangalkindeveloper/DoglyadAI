package com.medical.doglyad.ai.module.photoview

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

data class PhotoViewImageTransform
constructor(
    val scale: Float = 1f,
    val offset: Offset = Offset.Zero,
) {
    fun position(
        normalizedPoint: Offset,
        imageSize: Size,
        center: Offset,
    ): Offset =
        Offset(
            center.x +
                offset.x +
                (normalizedPoint.x - .5f) *
                    imageSize.width *
                    scale,
            center.y +
                offset.y +
                (normalizedPoint.y - .5f) *
                    imageSize.height *
                    scale,
        )

    fun zoomed(
        to: Float,
        around: Offset,
        center: Offset,
    ): PhotoViewImageTransform {
        val clampedScale =
            to.coerceIn(
                1f,
                5f,
            )
        val ratio = clampedScale / scale
        return PhotoViewImageTransform(
            clampedScale,
            Offset(
                (center.x + offset.x - around.x) * ratio + around.x -
                    center.x,
                (center.y + offset.y - around.y) * ratio + around.y -
                    center.y,
            ),
        )
    }

    fun constrained(
        imageSize: Size,
        viewport: Size,
        center: Offset,
    ): PhotoViewImageTransform {
        if (scale <= 1f) return PhotoViewImageTransform()
        return copy(
            offset =
                Offset(
                    constrainedOffset(
                        offset.x,
                        imageSize.width * scale,
                        viewport.width,
                        center.x,
                    ),
                    constrainedOffset(
                        offset.y,
                        imageSize.height * scale,
                        viewport.height,
                        center.y,
                    ),
                ),
        )
    }

    private fun constrainedOffset(
        offset: Float,
        length: Float,
        viewport: Float,
        center: Float,
    ): Float =
        if (length <= viewport) 0f
        else
            offset.coerceIn(
                viewport - length / 2 - center,
                length / 2 - center,
            )
}
