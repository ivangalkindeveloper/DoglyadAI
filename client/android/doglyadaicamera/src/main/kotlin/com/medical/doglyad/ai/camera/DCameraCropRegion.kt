package com.medical.doglyad.ai.camera

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

data class DCameraCropRegion
constructor(
    val rect: Rect,
    val previewSize: Size,
) {
    fun normalizedRect(
        imageSize: Size,
    ): Rect? {
        val values =
            listOf(
                rect.left,
                rect.top,
                rect.width,
                rect.height,
                previewSize.width,
                previewSize.height,
                imageSize.width,
                imageSize.height,
            )
        if (
            values.any { !it.isFinite() } ||
                rect.width <= 0 ||
                rect.height <= 0 ||
                previewSize.width <= 0 ||
                previewSize.height <= 0 ||
                imageSize.width <= 0 ||
                imageSize.height <= 0 ||
                rect.left < 0 ||
                rect.top < 0 ||
                rect.right > previewSize.width ||
                rect.bottom > previewSize.height
        )
            return null
        val scale =
            maxOf(
                previewSize.width / imageSize.width,
                previewSize.height / imageSize.height,
            )
        val displayedWidth = imageSize.width * scale
        val displayedHeight = imageSize.height * scale
        val x = (rect.left + (displayedWidth - previewSize.width) / 2) / displayedWidth
        val y = (rect.top + (displayedHeight - previewSize.height) / 2) / displayedHeight
        return Rect(
            x,
            y,
            x + rect.width / displayedWidth,
            y + rect.height / displayedHeight,
        )
    }
}
