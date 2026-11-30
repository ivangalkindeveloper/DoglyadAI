package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color

class DButtonStyle
constructor(
    private val type: DButtonStyleType,
    private val backgroundColor: Color? = null,
) {
    @Composable
    fun makeBody(
        isEnabled: Boolean,
        isPressed: Boolean,
        modifier: Modifier = Modifier,
        content: @Composable (Color) -> Unit,
    ) {
        val theme = DTheme.current
        val foreground =
            if (!isEnabled) theme.color.grayscalePlacehold
            else
                when (type) {
                    DButtonStyleType.primaryButton,
                    DButtonStyleType.primaryCircle,
                    DButtonStyleType.primaryChip -> theme.color.grayscaleBackground
                    DButtonStyleType.circle,
                    DButtonStyleType.card,
                    DButtonStyleType.chip -> theme.color.grayscaleHeader
                    DButtonStyleType.primaryText -> theme.color.primaryDefault
                    DButtonStyleType.textWeak -> theme.color.grayscaleBackgroundWeak
                }
        val opacity by
            animateFloatAsState(
                if (isPressed) .6f else 1f,
                tween(
                    100,
                    easing = LinearOutSlowInEasing,
                ),
            )
        val width =
            when (type) {
                DButtonStyleType.primaryButton,
                DButtonStyleType.primaryText,
                DButtonStyleType.card,
                DButtonStyleType.textWeak -> Modifier.fillMaxWidth()
                DButtonStyleType.primaryCircle,
                DButtonStyleType.circle ->
                    Modifier.width(
                        theme.size.s56,
                    )
                DButtonStyleType.primaryChip,
                DButtonStyleType.chip -> Modifier
            }
        val background =
            when (type) {
                DButtonStyleType.primaryText,
                DButtonStyleType.textWeak -> Modifier
                DButtonStyleType.primaryCircle ->
                    Modifier.drawBehind {
                        if (isEnabled)
                            drawCircle(
                                theme.color
                                    .gradientPrimaryWeak,
                            )
                        else
                            drawCircle(
                                theme.color.grayscaleInput,
                            )
                    }
                DButtonStyleType.circle ->
                    Modifier.drawBehind {
                        drawCircle(
                            if (isEnabled) backgroundColor ?: theme.color.grayscaleBackground
                            else theme.color.grayscaleInput,
                        )
                    }
                DButtonStyleType.primaryButton,
                DButtonStyleType.primaryChip ->
                    if (isEnabled)
                        Modifier.background(
                            theme.color.gradientPrimaryWeak,
                            CircleShape,
                        )
                    else
                        Modifier.background(
                            theme.color.grayscaleInput,
                            CircleShape,
                        )
                DButtonStyleType.card,
                DButtonStyleType.chip ->
                    Modifier.background(
                        if (isEnabled) backgroundColor ?: theme.color.grayscaleBackground
                        else theme.color.grayscaleInput,
                        CircleShape,
                    )
            }
        Box(
            width
                .heightIn(
                    min = theme.size.s48,
                )
                .alpha(
                    opacity,
                )
                .then(
                    background,
                )
                .then(
                    modifier,
                )
                .padding(
                    theme.size.s14,
                ),
            contentAlignment = Alignment.Center,
        ) {
            content(
                foreground,
            )
        }
    }
}
