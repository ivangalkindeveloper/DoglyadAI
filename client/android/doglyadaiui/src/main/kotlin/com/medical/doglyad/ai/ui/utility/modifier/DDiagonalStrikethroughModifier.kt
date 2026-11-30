package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

fun Modifier.dDiagonalStrikethrough(
    color: Color,
): Modifier = composed {
    val theme = DTheme.current
    drawWithContent {
        drawContent()
        val padding = theme.size.s4.toPx()
        val height =
            (size.height - padding * 2).coerceAtLeast(
                0f,
            )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(
                padding,
                padding + height * .8f,
            ),
            androidx.compose.ui.geometry.Offset(
                size.width - padding,
                padding + height * .2f,
            ),
            theme.size.s1.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
