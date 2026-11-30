package com.medical.doglyad.ai.application.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*
import kotlin.math.*

@Composable
fun ExpandableContentView(
    text: String,
    backgroundColor: Color,
    collapsedLineLimit: Int,
    collapsedFontSize: Float = 16f,
    collapsedLineSpacing: Float = 2.4f,
    onTapContent: (() -> Unit)?,
    content: @Composable () -> Unit,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val font =
        theme.typography.textMedium.copy(
            fontSize = collapsedFontSize.sp,
        )
    val lineHeight =
        measurer
            .measure(
                "M",
                font,
            )
            .size
            .height
    val lineCount =
        max(
            1,
            collapsedLineLimit,
        )
    val collapsedHeight =
        ceil(
            lineHeight * lineCount +
                with(
                    density,
                ) {
                    collapsedLineSpacing.sp.toPx()
                } * (lineCount - 1),
        )
    var isExpanded by
        remember(
            text,
        ) {
            mutableStateOf(
                false,
            )
        }
    var contentHeight by remember {
        mutableIntStateOf(
            0,
        )
    }
    val isExpandable = contentHeight > collapsedHeight + .5f
    val isShowingExpandedContent = isExpanded && isExpandable
    val targetHeight =
        if (isExpandable && !isShowingExpandedContent) collapsedHeight else contentHeight.toFloat()
    val animatedHeight by
        animateFloatAsState(
            targetHeight,
            theme.animation,
            label = "ExpandableContentHeight",
        )
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s4,
            ),
    ) {
        Box(
            Modifier.fillMaxWidth(),
        ) {
            Box(
                Modifier.fillMaxWidth().clipToBounds().layout { measurable, constraints ->
                    val placeable =
                        measurable.measure(
                            constraints.copy(
                                minHeight = 0,
                                maxHeight =
                                    Constraints.Infinity,
                            ),
                        )
                    val isFirstMeasurement = contentHeight == 0
                    contentHeight = placeable.height
                    val height =
                        if (isFirstMeasurement)
                            min(
                                placeable.height,
                                collapsedHeight.roundToInt(),
                            )
                        else
                            animatedHeight
                                .roundToInt()
                                .coerceIn(
                                    0,
                                    placeable.height,
                                )
                    layout(
                        placeable.width,
                        constraints.constrainHeight(
                            height,
                        ),
                    ) {
                        placeable.placeRelative(
                            0,
                            0,
                        )
                    }
                },
            ) {
                ExpandableContentTapView(
                    content,
                    onTapContent,
                    isDisabled,
                )
            }
            if (isExpandable && !isShowingExpandedContent) {
                Row(
                    Modifier.align(
                        Alignment.BottomEnd,
                    ),
                ) {
                    DTextFade(
                        backgroundColor,
                    )
                    Box(
                        Modifier.background(
                            backgroundColor,
                        ),
                    ) {
                        ExpandableContentButtonView(
                            false,
                            { isExpanded = !isExpanded },
                            isDisabled,
                        )
                    }
                }
            }
        }
        if (isShowingExpandedContent)
            Box(
                Modifier.align(
                    Alignment.End,
                ),
            ) {
                ExpandableContentButtonView(
                    true,
                    { isExpanded = !isExpanded },
                    isDisabled,
                )
            }
    }
}

@Composable
private fun ExpandableContentButtonView(
    isShowingExpandedContent: Boolean,
    onTap: () -> Unit,
    isDisabled: Boolean,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    DTextButton(
        onTap,
        content = {
            DText(
                l10n[
                    if (isShowingExpandedContent) L10NKey.buttonCollapse
                    else L10NKey.buttonExpand],
                font = theme.typography.linkSmall,
                color = theme.color.primaryDefault,
            )
        },
        isDisabled = isDisabled,
    )
}

@Composable
private fun ExpandableContentTapView(
    content: @Composable () -> Unit,
    onTapContent: (() -> Unit)?,
    isDisabled: Boolean,
) {
    if (onTapContent != null)
        DTextButton(
            onTapContent,
            content = {
                ExpandableContentAlignedView(
                    content,
                )
            },
            isDisabled = isDisabled,
        )
    else
        ExpandableContentAlignedView(
            content,
        )
}

@Composable
private fun ExpandableContentAlignedView(
    content: @Composable () -> Unit,
) {
    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopStart,
    ) {
        content()
    }
}
