package com.medical.doglyad.ai.module.menu

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "01 MenuContentState HistoryCountAvailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview01() =
    MenuPreviewView(
        reportsCount = 12,
        isScrollEnd = false,
    )

@Preview(
    name =
        "02 MenuContentState HistoryCountAvailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview02() =
    MenuPreviewView(
        reportsCount = 12,
        isScrollEnd = true,
    )

@Preview(
    name = "03 MenuContentState HistoryCountUnavailable",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview03() =
    MenuPreviewView(
        reportsCount = null,
        isScrollEnd = false,
    )

@Preview(
    name =
        "04 MenuContentState HistoryCountUnavailable ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview04() =
    MenuPreviewView(
        reportsCount = null,
        isScrollEnd = true,
    )

@Preview(
    name = "05 MenuContentState NoCompletedReports",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview05() =
    MenuPreviewView(
        reportsCount = 0,
        isScrollEnd = false,
    )

@Preview(
    name =
        "06 MenuContentState NoCompletedReports ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun MenuPreview06() =
    MenuPreviewView(
        reportsCount = 0,
        isScrollEnd = true,
    )
