package com.medical.doglyad.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DScrollVStack(
    alignment: Alignment.Horizontal = Alignment.Start,
    spacing: Dp? = null,
    padding: PaddingValues = PaddingValues(),
    content: @Composable ColumnScope.() -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val scrollState = rememberScrollState()
    val headerState = remember { DStretchyHeaderState() }
    val overscrollEffect = rememberOverscrollEffect()
    val isPreviewScrollEnd = LocalDPreviewScrollEnd.current
    LaunchedEffect(
        isPreviewScrollEnd,
        scrollState.maxValue,
    ) {
        if (isPreviewScrollEnd)
            scrollState.scrollTo(
                scrollState.maxValue,
            )
    }
    CompositionLocalProvider(
        LocalDStretchyHeaderState provides headerState,
    ) {
        Column(
            Modifier.nestedScroll(
                    headerState,
                )
                .verticalScroll(
                    scrollState,
                    overscrollEffect =
                        if (headerState.headerCount > 0) null
                        else overscrollEffect,
                )
                .graphicsLayer { translationY = headerState.stretch }
                .padding(
                    padding,
                )
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    spacing ?: DTheme.current.size.s16,
                ),
            horizontalAlignment = alignment,
            content = content,
        )
    }
}
