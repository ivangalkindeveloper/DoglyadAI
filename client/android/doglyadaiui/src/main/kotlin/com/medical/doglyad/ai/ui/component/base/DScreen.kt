package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable
fun DScreen(
    title: String? = null,
    subTitle: String? = null,
    backgroundColor: Color? = null,
    onTapBack: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    toolbarContent: (@Composable () -> Unit)? = null,
    onTapBody: (() -> Unit)? = null,
    content: @Composable (Dp, Dp) -> Unit,
    bottom: (@Composable () -> Unit)? = null,
    keyboardToolbar: (@Composable () -> Unit)? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val density = LocalDensity.current
    val navigationInset =
        WindowInsets.navigationBars.getBottom(
            density,
        )
    val bottomPadding =
        with(
            density,
        ) {
            (theme.size.adaptiveCornerRadius / 6).roundToPx()
        }
    var toolbarHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    var bottomHeight by remember {
        mutableStateOf(
            0.dp,
        )
    }
    val isShowsToolbar =
        title != null ||
            subTitle != null ||
            onTapBack != null ||
            leading != null ||
            titleContent != null ||
            trailing != null ||
            toolbarContent != null
    DMaterialSource(
        Modifier.fillMaxSize(),
    ) {
        DMaterialScope {
            Box(
                Modifier.fillMaxSize()
                    .background(
                        backgroundColor
                            ?: theme.color
                                .grayscaleBackgroundWeak,
                    )
                    .semantics { testTagsAsResourceId = true }
                    .dAccessibility(
                        accessibilityElement,
                        accessibilityIdentifier,
                    ),
            ) {
                DScreenBodyView(
                    if (isShowsToolbar) toolbarHeight
                    else 0.dp,
                    maxOf(
                        if (bottom != null) bottomHeight
                        else 0.dp,
                        with(
                            density,
                        ) {
                            navigationInset.toDp()
                        },
                    ),
                    onTapBody,
                    content,
                )
                if (bottom != null)
                    Layout(
                        content = bottom,
                        modifier =
                            Modifier.align(
                                    Alignment.BottomCenter,
                                )
                                .fillMaxWidth()
                                .dMaterial(
                                    DMaterial
                                        .ultraThinMaterial,
                                    DRoundedCorner(
                                        theme.size
                                            .adaptiveCornerRadius,
                                        setOf(
                                            DRoundedCorner.Corner
                                                .topLeft,
                                            DRoundedCorner.Corner
                                                .topRight,
                                        ),
                                    ),
                                )
                                .onSizeChanged {
                                    bottomHeight =
                                        with(
                                            density,
                                        ) {
                                            it.height.toDp()
                                        }
                                },
                    ) { measurables, constraints ->
                        val padding = navigationInset + bottomPadding * 2
                        val placeables =
                            measurables.map {
                                it.measure(
                                    constraints
                                        .copy(
                                            minHeight = 0,
                                        )
                                        .offset(
                                            vertical =
                                                -padding,
                                        ),
                                )
                            }
                        val contentHeight = placeables.maxOfOrNull { it.height } ?: 0
                        val height = if (contentHeight == 0) 0 else contentHeight + padding
                        layout(
                            constraints.maxWidth,
                            constraints.constrainHeight(
                                height,
                            ),
                        ) {
                            placeables.forEach {
                                it.placeRelative(
                                    0,
                                    bottomPadding,
                                )
                            }
                        }
                    }
                if (isShowsToolbar)
                    DScreenToolbarView(
                        title,
                        subTitle,
                        onTapBack,
                        leading,
                        titleContent,
                        trailing,
                        toolbarContent,
                        modifier =
                            Modifier.align(
                                    Alignment.TopCenter,
                                )
                                .onSizeChanged {
                                    toolbarHeight =
                                        with(
                                            density,
                                        ) {
                                            it.height.toDp()
                                        }
                                },
                    )
                if (keyboardToolbar != null)
                    Box(
                        Modifier.align(
                                Alignment.BottomCenter,
                            )
                            .imePadding(),
                    ) {
                        keyboardToolbar()
                    }
            }
        }
    }
}
