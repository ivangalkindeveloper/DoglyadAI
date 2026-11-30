package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp

@Composable
fun DThemeWrapperModifier(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    var screenCornerRadius by
        remember(
            view,
            density,
        ) {
            mutableStateOf(
                0.dp,
            )
        }
    BoxWithConstraints(
        Modifier.fillMaxSize().onGloballyPositioned {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                val radius =
                    view.rootWindowInsets
                        ?.getRoundedCorner(
                            android.view.RoundedCorner
                                .POSITION_BOTTOM_LEFT,
                        )
                        ?.radius ?: 0
                screenCornerRadius =
                    with(
                        density,
                    ) {
                        radius.toDp()
                    }
            }
        },
    ) {
        val theme =
            remember(
                maxWidth,
                maxHeight,
                screenCornerRadius,
            ) {
                DTheme(
                    DColor.light,
                    DSize(
                        maxWidth,
                        maxHeight,
                        screenCornerRadius,
                    ),
                    DTypography.shared,
                )
            }
        val color = theme.color
        val typography = theme.typography
        SideEffect {
            var context = view.context
            while (context is android.content.ContextWrapper && context !is android.app.Activity) {
                context = context.baseContext
            }
            if (context is android.app.Activity) {
                val controller =
                    androidx.core.view.WindowCompat
                        .getInsetsController(
                            context.window,
                            view,
                        )
                val isLight = color.grayscaleBackground.luminance() > .5f
                controller.isAppearanceLightStatusBars = isLight
                controller.isAppearanceLightNavigationBars = isLight
            }
        }
        CompositionLocalProvider(
            LocalDTheme provides theme,
        ) {
            MaterialTheme(
                colorScheme =
                    lightColorScheme(
                        primary = color.primaryDefault,
                        onPrimary =
                            color.grayscaleBackground,
                        background =
                            color.grayscaleBackground,
                        surface = color.grayscaleBackground,
                        onSurface = color.grayscaleHeader,
                        surfaceVariant =
                            color.grayscaleInput,
                        outline = color.grayscaleLine,
                        error = color.dangerDefault,
                    ),
                typography =
                    Typography(
                        bodyLarge = typography.textMedium,
                        bodyMedium = typography.textSmall,
                        bodySmall = typography.textXSmall,
                        titleLarge =
                            typography.displayMediumBold,
                        titleMedium =
                            typography.displaySmallBold,
                        titleSmall = typography.linkMedium,
                        labelLarge = typography.linkMedium,
                        labelMedium = typography.linkSmall,
                        labelSmall = typography.linkXSmall,
                        headlineLarge =
                            typography.displayHuge,
                        headlineMedium =
                            typography.displayLarge,
                        headlineSmall =
                            typography.displayMedium,
                        displayLarge =
                            typography.displayHuge,
                        displayMedium =
                            typography.displayLarge,
                        displaySmall =
                            typography.displaySmall,
                    ),
                content = { DMaterialScope { content() } },
            )
        }
    }
}
