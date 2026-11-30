package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity

@Composable
fun <Focus> DFocusScrollView(
    focus: Focus?,
    anchor: Float = .35f,
    content: @Composable ColumnScope.() -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val controller = remember { DFocusScrollController() }
    val proxy = rememberScrollState()
    val isPreviewScrollEnd = LocalDPreviewScrollEnd.current
    LaunchedEffect(
        isPreviewScrollEnd,
        proxy.maxValue,
    ) {
        if (isPreviewScrollEnd)
            proxy.scrollTo(
                proxy.maxValue,
            )
    }
    val animation = DTheme.current.animation
    val keyboardHeight =
        WindowInsets.ime.getBottom(
            LocalDensity.current,
        )
    LaunchedEffect(
        focus,
        keyboardHeight,
    ) {
        withFrameNanos {}
        controller.scroll(
            focus,
            proxy,
            anchor,
            animation,
        )
    }
    CompositionLocalProvider(
        LocalDFocusScrollController provides controller,
        LocalDFocusScrollState provides proxy,
    ) {
        Box(
            Modifier.fillMaxSize()
                .imePadding()
                .onGloballyPositioned {
                    controller.updateViewport(
                        it.boundsInRoot(),
                    )
                }
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
        ) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(
                        proxy,
                    ),
                content = content,
            )
        }
    }
}

internal val LocalDFocusScrollController =
    staticCompositionLocalOf<DFocusScrollController?> { null }
internal val LocalDFocusScrollState = staticCompositionLocalOf<ScrollState?> { null }

@Composable
fun <Focus> DFocusScrollView(
    focus: Focus?,
    focusIndexes: Map<Focus, Int>,
    padding: PaddingValues,
    anchor: Float = .35f,
    modifier: Modifier = Modifier,
    lazyContent:
        androidx.compose.foundation.lazy.LazyListScope.(
        ) -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val proxy = androidx.compose.foundation.lazy.rememberLazyListState()
    val isPreviewScrollEnd = LocalDPreviewScrollEnd.current
    val keyboardHeight =
        WindowInsets.ime.getBottom(
            LocalDensity.current,
        )
    LaunchedEffect(
        focus,
        keyboardHeight,
    ) {
        withFrameNanos {}
        val index = focusIndexes[focus] ?: return@LaunchedEffect
        proxy.animateScrollToItem(
            index,
            -(proxy.layoutInfo.viewportSize.height * anchor)
                .toInt(),
        )
    }
    LaunchedEffect(
        isPreviewScrollEnd,
        proxy.layoutInfo.totalItemsCount,
    ) {
        if (isPreviewScrollEnd && proxy.layoutInfo.totalItemsCount > 0) {
            proxy.scrollToItem(
                proxy.layoutInfo.totalItemsCount - 1,
            )
        }
    }
    androidx.compose.foundation.lazy.LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .imePadding()
                .dAccessibility(
                    accessibilityElement,
                    accessibilityIdentifier,
                ),
        state = proxy,
        contentPadding = padding,
        content = lazyContent,
    )
}
