package com.medical.doglyad.ai.ui

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.*

class DRoundedCorner
constructor(
    private val radius: Dp,
    private val corners: Set<Corner>,
) : Shape {
    enum class Corner {
        topLeft,
        topRight,
        bottomLeft,
        bottomRight,
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline =
        AbsoluteRoundedCornerShape(
                topLeft =
                    if (Corner.topLeft in corners) radius
                    else 0.dp,
                topRight =
                    if (Corner.topRight in corners) radius
                    else 0.dp,
                bottomLeft =
                    if (Corner.bottomLeft in corners) radius
                    else 0.dp,
                bottomRight =
                    if (Corner.bottomRight in corners) radius
                    else 0.dp,
            )
            .createOutline(
                size,
                layoutDirection,
                density,
            )
}
